package com.shindoclient.management.mods.impl.asyncscreenshot

import com.shindoclient.Shindo
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.management.mods.impl.AsyncScreenshotMod
import com.shindoclient.management.notification.NotificationManager
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.OpenGlHelper
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL12
import java.awt.image.BufferedImage
import java.io.File
import java.nio.IntBuffer
import java.text.SimpleDateFormat
import java.util.*
import javax.imageio.ImageIO
import kotlin.concurrent.Volatile


class AsyncScreenshots: Thread {


	private val width: Int
	private val height: Int
	private val pixelValues: IntArray

	constructor(width: Int, height: Int, pixelValues: IntArray) {
		this.width = width
		this.height = height
		this.pixelValues = pixelValues
	}

	override fun run() {
		processPixelValues(pixelValues, width, height)
		val screenshot = getTimestampedPNGFileForDirectory()

		try {
			val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
			image.setRGB(0, 0, width, height, pixelValues, 0, width)
			ImageIO.write(image, "png", screenshot)

			if (AsyncScreenshotMod.getInstance().getMessageSetting().isToggled()) {
				Shindo.getInstance().getNotificationManager().postScreenshot(screenshot)
			}

			if (AsyncScreenshotMod.getInstance().getClipboardSetting().isToggled()) {
				NotificationManager.copyScreenshotToClipboard(screenshot)
			}
		} catch (e: Exception) {
			e.printStackTrace()
		}
	}

	private fun processPixelValues(pixels: IntArray, displayWidth: Int, displayHeight: Int) {
		val xValues = IntArray(displayWidth)
		val yValues = displayHeight shr 1
		var `val` = 0
		while (`val` < yValues) {
			System.arraycopy(pixels, `val` * displayWidth, xValues, 0, displayWidth)
			System.arraycopy(pixels, (displayHeight - 1 - `val`) * displayWidth, pixels, `val` * displayWidth, displayWidth)
			System.arraycopy(xValues, 0, pixels, (displayHeight - 1 - `val`) * displayWidth, displayWidth)
			++`val`
		}
	}

	companion object {
		@Volatile private var pendingCapture = false
		private var pixelBuffer: IntBuffer? = null

		@JvmStatic
		fun requestScreenshot() {
			pendingCapture = true
		}

		@JvmStatic
		fun isPendingCapture(): Boolean {
			return pendingCapture
		}

		@JvmStatic
		fun capturePendingScreenshot(mc: Minecraft) {
			if (!pendingCapture) {
				return
			}
			pendingCapture = false

			val buffer = mc.framebuffer
			var width = mc.displayWidth
			var height = mc.displayHeight

			if (OpenGlHelper.isFramebufferEnabled()) {
				width = buffer.framebufferTextureWidth
				height = buffer.framebufferTextureHeight
			}

			val scale = width * height
			if (pixelBuffer == null || pixelBuffer!!.capacity() < scale) {
				pixelBuffer = BufferUtils.createIntBuffer(scale)
			}

			val pixels = IntArray(scale)

			GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1)
			GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1)
			pixelBuffer?.clear()

			if (OpenGlHelper.isFramebufferEnabled()) {
				GlStateManager.bindTexture(buffer.framebufferTexture)
				GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer)
			} else {
				GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer)
			}

			pixelBuffer?.get(pixels)
			AsyncScreenshots(width, height, pixels).start()

			// Render notifications now that the clean framebuffer has been captured so there is no flicker
			EventRenderNotification().call()
		}

		@JvmStatic
		fun getTimestampedPNGFileForDirectory(): File {
			val dateFormatting = SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(Date())
			var screenshotCount = 1
			var screenshot: File

			while (true) {
				screenshot = File(Shindo.getInstance().getFileManager().getScreenshotDir(), dateFormatting + (if (screenshotCount == 1) "" else ("_" + screenshotCount)) + ".png")
				if (!screenshot.exists()) {
					break
				}

				++screenshotCount
			}

			return screenshot
		}
	}
}