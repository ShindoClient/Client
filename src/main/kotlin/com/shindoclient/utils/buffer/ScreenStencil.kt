package com.shindoclient.utils.buffer

import com.shindoclient.Shindo.Companion.getInstance
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import org.lwjgl.nanovg.NVGLUFramebuffer
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.opengl.GL11
import org.lwjgl3.BufferUtils
import java.nio.FloatBuffer

class ScreenStencil {
	private val mc: Minecraft = Minecraft.getMinecraft()
	private val clearColorBuffer: FloatBuffer = BufferUtils.createFloatBuffer(16)

	private var fbWidth = 0
	private var fbHeight: Int = 0
	private var fb: NVGLUFramebuffer? = null

	fun wrap(task: Runnable, x: Float, y: Float, width: Float, height: Float, radius: Float, alpha: Float) {
		val sr = ScaledResolution(mc)
		val nvg = getInstance().getNanoVGManager()
		val factor = sr.scaleFactor

		if (fbWidth != mc.displayWidth || fbHeight != mc.displayHeight) {
			close()
		}

		if (fb == null) {
			fbWidth = mc.displayWidth
			fbHeight = mc.displayHeight
			fb = NanoVGGL2.nvgluCreateFramebuffer(nvg.getContext(), mc.displayWidth, mc.displayHeight, 0)
		}

		NanoVGGL2.nvgluBindFramebuffer(nvg.getContext(), fb)

		GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight)

		clearColorBuffer.clear()
		GL11.glGetFloat(GL11.GL_COLOR_CLEAR_VALUE, clearColorBuffer)

		GL11.glClearColor(0f, 0f, 0f, 0f)
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT)

		GL11.glClearColor(clearColorBuffer.get(0), clearColorBuffer.get(1), clearColorBuffer.get(2), clearColorBuffer.get(3))

		nvg.setupAndDraw(task)

		mc.framebuffer.bindFramebuffer(true)

		nvg.setupAndDraw(Runnable {
			val paint = nvg.getAvailablePaint()
			NanoVG.nvgGlobalAlpha(nvg.getContext(), alpha)
			NanoVG.nvgBeginPath(nvg.getContext())
			NanoVG.nvgRoundedRect(nvg.getContext(), x * factor, y * factor, width * factor, height * factor, radius * factor)
			NanoVG.nvgFillPaint(nvg.getContext(), NanoVG.nvgImagePattern(nvg.getContext(), 0f, 0f, mc.displayWidth.toFloat(), mc.displayHeight.toFloat(), 0f, fb!!.image(), 1f, paint))
			NanoVG.nvgFill(nvg.getContext())
		}, false)
	}

	fun wrap(task: Runnable, x: Float, y: Float, width: Float, height: Float, radius: Float) {
		wrap(task, x, y, width, height, radius, 1f)
	}

	fun close() {
		val nvg = getInstance().getNanoVGManager()

		if (fb != null) {
			NanoVGGL2.nvgluDeleteFramebuffer(nvg.getContext(), fb!!)
			fb = null
		}
	}
}
