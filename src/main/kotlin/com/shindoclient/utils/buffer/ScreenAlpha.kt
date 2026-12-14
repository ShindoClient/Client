package com.shindoclient.utils.buffer

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.nanovg.NanoVGManager
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.Minecraft
import org.lwjgl.nanovg.NVGLUFramebuffer
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.opengl.GL11
import org.lwjgl3.BufferUtils
import java.nio.FloatBuffer
import kotlin.math.min

class ScreenAlpha {
	private val mc: Minecraft = Minecraft.getMinecraft()
	private val clearColorBuffer: FloatBuffer = BufferUtils.createFloatBuffer(16)

	private var fbWidth = 0
	private var fbHeight: Int = 0
	private var fb: NVGLUFramebuffer? = null

	fun wrap(task: Runnable, alphaProgress: Float, blurStrength: Float) {
		val nvg = getInstance().getNanoVGManager()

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

		if (blurStrength > 0.01f) {
			Blur.blurInPlace(fb, blurStrength)
		}

		mc.framebuffer.bindFramebuffer(true)

		nvg.setupAndDraw(Runnable {
			nvg.setAlpha(min(alphaProgress, 1.0f))
			val paint = nvg.getAvailablePaint()

			NanoVG.nvgBeginPath(nvg.getContext())

			NanoVG.nvgRect(nvg.getContext(), 0f, 0f, mc.displayWidth.toFloat(), mc.displayHeight.toFloat())

			NanoVG.nvgFillPaint(nvg.getContext(), NanoVG.nvgImagePattern(nvg.getContext(), 0f, 0f, mc.displayWidth.toFloat(), mc.displayHeight.toFloat(), 0f, fb!!.image(), 1f, paint))
			NanoVG.nvgFill(nvg.getContext())
		}, false)
	}

	fun wrap(task: Runnable, alphaProgress: Float) {
		wrap(task, alphaProgress, 0.0f)
	}

	fun close() {
		val nvg: NanoVGManager = getInstance().getNanoVGManager()

		if (fb != null) {
			NanoVGGL2.nvgluDeleteFramebuffer(nvg.getContext(), fb!!)
			fb = null
		}
	}
}
