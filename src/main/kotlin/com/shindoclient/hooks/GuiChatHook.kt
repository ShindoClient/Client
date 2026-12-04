package com.shindoclient.hooks

import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.render.RenderUtils
import com.shindoclient.utils.translate.Translator
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.EnumChatFormatting
import java.awt.Color

object GuiChatHook {
	private val mc: Minecraft = Minecraft.getMinecraft()
	var isToggled: Boolean = false
		private set
	private var translateTo = Translator.JAPANESE

	@JvmStatic
	fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val sr = ScaledResolution(mc)
		val fr = mc.fontRendererObj
		val isOn = if (isToggled) EnumChatFormatting.GREEN.toString() + "On" else EnumChatFormatting.RED.toString() + "Off"
		val translateText = "Translate: " + isOn
		val toText = "To: " + translateTo

		RenderUtils.drawRect(2f, (sr.scaledHeight - 30).toFloat(), (fr.getStringWidth(translateText) + 5).toFloat(), 14f, ColorUtils.getColorByInt(Int.MIN_VALUE))
		fr.drawString(translateText, 5, sr.scaledHeight - 27, Color.WHITE.rgb)

		RenderUtils.drawRect((2 + fr.getStringWidth(translateText) + 10).toFloat(), (sr.scaledHeight - 30).toFloat(), (fr.getStringWidth(toText) + 5).toFloat(), 14f, ColorUtils.getColorByInt(Int.MIN_VALUE))
		fr.drawString(toText, 2 + fr.getStringWidth(translateText) + 10 + 3, sr.scaledHeight - 27, Color.WHITE.rgb)
	}

	@JvmStatic
	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val sr = ScaledResolution(mc)
		val fr = mc.fontRendererObj
		val isOn = if (isToggled) EnumChatFormatting.GREEN.toString() + "On" else EnumChatFormatting.RED.toString() + "Off"
		val translateText = "Translate: " + isOn
		val toText = "To: " + translateTo

		if (MouseUtils.isInside(mouseX, mouseY, 2.0, (sr.scaledHeight - 30).toDouble(), (fr.getStringWidth(translateText) + 5).toDouble(), 14.0) && mouseButton == 0) {
			isToggled = !isToggled
		}

		if (MouseUtils.isInside(mouseX, mouseY, (2 + fr.getStringWidth(translateText) + 10).toDouble(), (sr.scaledHeight - 30).toDouble(), (fr.getStringWidth(toText) + 5).toDouble(), 14.0) && mouseButton == 0) {
			if (translateTo == Translator.JAPANESE) {
				translateTo = Translator.ENGLISH
			} else if (translateTo == Translator.ENGLISH) {
				translateTo = Translator.CHINESE_TRADITIONAL
			} else if (translateTo == Translator.CHINESE_TRADITIONAL) {
				translateTo = Translator.CHINESE_SIMPLIFIED
			} else if (translateTo == Translator.CHINESE_SIMPLIFIED) {
				translateTo = Translator.JAPANESE
			}
		}
	}

	@JvmStatic
	fun sendTranslatedMessage(message: String) {
		var lastMessage = message

		if (!lastMessage.startsWith(".shindocmd") || !lastMessage.startsWith("/")) {
			try {
				lastMessage = Translator.translate(lastMessage, Translator.AUTO_DETECT, translateTo)
			} catch (e: Exception) {
			}
		}

		mc.ingameGUI.chatGUI.addToSentMessages(lastMessage)
		mc.thePlayer.sendChatMessage(lastMessage)
	}
}
