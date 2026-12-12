package com.shindoclient.management.mods.impl.asyncscreenshot

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.mods.impl.AsyncScreenshotMod
import net.minecraft.client.Minecraft
import net.minecraft.event.ClickEvent
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatStyle
import net.minecraft.util.EnumChatFormatting
import java.awt.image.BufferedImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import javax.imageio.ImageIO


class AsyncScreenshots: Thread {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private var image: BufferedImage? = null
	private lateinit var screenshot: File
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
		screenshot = getTimestampedPNGFileForDirectory()

		try {
			image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
			image!!.setRGB(0, 0, width, height, pixelValues, 0, width)
			ImageIO.write(image, "png", screenshot)

			if (AsyncScreenshotMod.getInstance().getMessageSetting().isToggled()) {
				mc.ingameGUI.chatGUI
					.printChatMessage(ChatComponentText(EnumChatFormatting.UNDERLINE.toString() + "Saved screenshot" + EnumChatFormatting.RESET + " ").appendSibling(ChatComponentText("[Open] ").setChatStyle(ChatStyle().setColor(EnumChatFormatting.GOLD)
						.setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd screenshot open " + screenshot.getName())))
						.appendSibling(ChatComponentText("[Copy] ").setChatStyle(ChatStyle().setColor(EnumChatFormatting.BLUE)
							.setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd screenshot copy " + screenshot.getName())))
							.appendSibling(ChatComponentText("[Delete]").setChatStyle(ChatStyle().setColor(EnumChatFormatting.RED)
								.setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd screenshot del " + screenshot.getName())))))))
			}

			if (AsyncScreenshotMod.getInstance().getClipboardSetting().isToggled()) {
				mc.thePlayer.sendChatMessage(".shindocmd screenshot copy " + screenshot.getName())
			}
		} catch (e: Exception) {
			ShindoLogger.error("Failed to save screenshot: ", e)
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
		@JvmStatic
		fun getTimestampedPNGFileForDirectory(): File {
			val dateFormatting: String? = SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(Date())
			var screenshotCount = 1
			var screenshot: File

			while (true) {
				screenshot = File(getInstance().getFileManager().getScreenshotDir(), dateFormatting + (if (screenshotCount == 1) "" else ("_$screenshotCount")) + ".png")
				if (!screenshot.exists()) {
					break
				}

				++screenshotCount
			}

			return screenshot
		}
	}
}