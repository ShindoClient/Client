package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.utils.GlUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.shader.Framebuffer
import org.lwjgl.opengl.GL11
import java.awt.Color

class GuiSplashScreen {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private var framebuffer: Framebuffer? = null

	private var fadeAnimation: Animation? = null

	fun draw() {
		framebuffer = GlUtils.createFrameBuffer(framebuffer)

		val sr = ScaledResolution(mc)
		val scaleFactor = sr.scaleFactor
		val nvg = NanoVGManager()

		if (fadeAnimation == null) {
			fadeAnimation = DecelerateAnimation(1000, 1.0)
			fadeAnimation!!.setDirection(Direction.FORWARDS)
			fadeAnimation!!.reset()
		}

		mc.updateDisplay()

		while (!fadeAnimation!!.isDone(Direction.FORWARDS)) {
			framebuffer!!.framebufferClear()
			framebuffer!!.bindFramebuffer(true)

			GlStateManager.matrixMode(GL11.GL_PROJECTION)
			GlStateManager.loadIdentity()
			GlStateManager.ortho(0.0, sr.scaledWidth.toDouble(), sr.scaledHeight.toDouble(), 0.0, 1000.0, 3000.0)
			GlStateManager.matrixMode(GL11.GL_MODELVIEW)
			GlStateManager.loadIdentity()
			GlStateManager.translate(0.0f, 0.0f, -2000.0f)
			GlStateManager.disableLighting()
			GlStateManager.disableFog()
			GlStateManager.disableDepth()
			GlStateManager.enableTexture2D()

			GlStateManager.color(0f, 0f, 0f, 0f)
			GlStateManager.enableBlend()
			GlStateManager.enableAlpha()
			GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)

			nvg.setupAndDraw(Runnable {
				nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), sr.scaledHeight.toFloat(), Color.BLACK)
				nvg.drawCenteredTextWithShadow(Shinconic.SHINDO, sr.scaledWidth / 2f, (sr.scaledHeight / 2f), Color(255, 255, 255, (fadeAnimation!!.getValue() * 255).toInt()).rgb, 0f, 130f, Fonts.SHINCONIC)
			})

			framebuffer!!.unbindFramebuffer()
			framebuffer!!.framebufferRender(sr.scaledWidth * scaleFactor, sr.scaledHeight * scaleFactor)

			GlUtils.setAlphaLimit(1f)

			mc.updateDisplay()
		}

		if (framebuffer != null) {
			framebuffer!!.deleteFramebuffer()
			framebuffer = null
		}

		Shindo.getInstance().setNanoVGManager(nvg)
	}
}
