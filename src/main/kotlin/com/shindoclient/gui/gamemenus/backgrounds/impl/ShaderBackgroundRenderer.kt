package com.shindoclient.gui.gamemenus.backgrounds.impl

import com.glideclient.render.offscreen.RenderTarget
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.profile.mainmenu.impl.ShaderBackground
import eu.shoroa.contrib.shader.uniform.Uniform
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.Sys
import org.lwjgl.input.Mouse
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.GL11
import java.io.IOException
import kotlin.math.max

class ShaderBackgroundRenderer: AbstractBackground() {
	private var target: RenderTarget? = null
	private var bg: ShaderBackground? = null
	private val mc: Minecraft = Minecraft.getMinecraft()
	private var nvgImage = 0
	private var imageTexture = 0
	private var imageWidth = 0
	private var imageHeight = 0
	private val INIT_TIME = Sys.getTime()

	override fun init() {
		target = RenderTarget(mc.displayWidth, mc.displayHeight)
		target!!.init()
	}

	override fun update(width: Float, height: Float) {
	}

	private fun resizeTargetToDisplay(nvg: NanoVGManager) {
		if (target!!.width != mc.displayWidth || target!!.height != mc.displayHeight) {
			if (nvgImage != 0) {
				NanoVG.nvgDeleteImage(nvg.getContext(), nvgImage)
				nvgImage = 0
			}
			imageTexture = 0
			imageWidth = 0
			imageHeight = 0
			target!!.resize(max(1, mc.displayWidth), max(1, mc.displayHeight))
		}
	}

	override fun draw(sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager, partialTicks: Float) {
		val renderWidth = sr.scaledWidth.toFloat()
		val renderHeight = sr.scaledHeight.toFloat()
		resizeTargetToDisplay(nvg)

		val cbg = instance.getProfileManager().getBackgroundManager().getCurrentBackground() as ShaderBackground
		if (cbg != this.bg) {
			this.bg = cbg
			try {
				bg!!.getShader().init()
			} catch (e: IOException) {
				throw RuntimeException(e)
			}
		}

		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS)
		GL11.glDisable(GL11.GL_DEPTH_TEST)
		GL11.glDisable(GL11.GL_CULL_FACE)
		GL11.glDisable(GL11.GL_BLEND)
		GL11.glColorMask(true, true, true, true)
		target!!.begin()
		GlStateManager.matrixMode(GL11.GL_PROJECTION)
		GlStateManager.pushMatrix()
		GlStateManager.loadIdentity()
		GL11.glOrtho(0.0, renderWidth.toDouble(), renderHeight.toDouble(), 0.0, -1.0, 1.0)
		GlStateManager.matrixMode(GL11.GL_MODELVIEW)
		GlStateManager.pushMatrix()
		GlStateManager.loadIdentity()
		GL11.glClearColor(0f, 0f, 0f, 1f)
		GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT)
		GL11.glEnable(GL11.GL_BLEND)
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
		GL11.glColorMask(true, true, true, false)
		try {
			bg!!.getShader().attach()
			bg!!.getShader().uniform(Uniform.makeFloat("time", (Sys.getTime() - INIT_TIME).toFloat() / Sys.getTimerResolution()))
			bg!!.getShader().uniform(Uniform.makeVec2("resolution", target!!.width.toFloat(), target!!.height.toFloat()))
			bg!!.getShader().uniform(Uniform.makeVec2("mouse", Mouse.getX().toFloat() / Display.getWidth(), (Display.getHeight() - Mouse.getY()).toFloat() / Display.getHeight()))
			bg!!.getShader().rect(0f, 0f, renderWidth, renderHeight)
		} finally {
			bg!!.getShader().detach()
			GlStateManager.popMatrix()
			GlStateManager.matrixMode(GL11.GL_PROJECTION)
			GlStateManager.popMatrix()
			GlStateManager.matrixMode(GL11.GL_MODELVIEW)
			target!!.end()
			GL11.glPopAttrib()
		}

		val texture = target!!.getTextureID()
		if (imageTexture != texture || imageWidth != target!!.width || imageHeight != target!!.height) {
			if (nvgImage != 0) {
				NanoVG.nvgDeleteImage(nvg.getContext(), nvgImage)
			}
			nvgImage = NanoVGGL2.nvglCreateImageFromHandle(nvg.getContext(), texture, target!!.width, target!!.height, NanoVG.NVG_IMAGE_FLIPY)
			imageTexture = texture
			imageWidth = target!!.width
			imageHeight = target!!.height
		}

		nvg.setupAndDraw(Runnable {
			val p = nvg.getAvailablePaint()
			NanoVG.nvgImagePattern(nvg.getContext(), 0f, 0f, renderWidth, renderHeight, 0f, nvgImage, 1f, p)
			NanoVG.nvgBeginPath(nvg.getContext())
			NanoVG.nvgRect(nvg.getContext(), 0f, 0f, renderWidth, renderHeight)
			NanoVG.nvgFillPaint(nvg.getContext(), p)
			NanoVG.nvgFill(nvg.getContext())
			NanoVG.nvgClosePath(nvg.getContext())
		})
	}
}