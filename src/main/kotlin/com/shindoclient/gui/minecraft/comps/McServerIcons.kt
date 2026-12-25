package com.shindoclient.gui.minecraft.comps

import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.util.ResourceLocation
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.system.MemoryUtil
import java.util.Base64

class McServerIcons {
	private val images = HashMap<String, Int>()

	fun draw(nvg: NanoVGManager, base64: String?, x: Float, y: Float, size: Float) {
		val image = if (base64 == null) 0 else images.getOrPut(base64) { load(nvg, base64) }

		if (image == 0) {
			nvg.drawRoundedImage(UNKNOWN, x, y, size, size, 4f)
			return
		}

		val context = nvg.getContext()
		val paint = nvg.getAvailablePaint()

		NanoVG.nvgBeginPath(context)
		NanoVG.nvgImagePattern(context, x, y, size, size, 0f, image, 1f, paint)
		NanoVG.nvgRoundedRect(context, x, y, size, size, 4f)
		NanoVG.nvgFillPaint(context, paint)
		NanoVG.nvgFill(context)
	}

	private fun load(nvg: NanoVGManager, base64: String): Int {
		val bytes = try {
			Base64.getMimeDecoder().decode(base64)
		} catch (ignored: IllegalArgumentException) {
			return 0
		}

		val buffer = MemoryUtil.memAlloc(bytes.size)
		return try {
			buffer.put(bytes)
			buffer.flip()
			NanoVG.nvgCreateImageMem(nvg.getContext(), 0, buffer)
		} finally {
			MemoryUtil.memFree(buffer)
		}
	}

	fun dispose(nvg: NanoVGManager) {
		images.values.filter { it != 0 }.forEach { NanoVG.nvgDeleteImage(nvg.getContext(), it) }
		images.clear()
	}

	private companion object {
		val UNKNOWN = ResourceLocation("textures/misc/unknown_server.png")
	}
}
