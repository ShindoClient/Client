package com.shindoclient.hooks

import com.shindoclient.management.mods.impl.ChatTranslateMod
import com.shindoclient.utils.ColorUtils.getColorByInt
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.render.RenderUtils.drawRect
import com.shindoclient.utils.translate.Translator
import com.shindoclient.utils.translate.Translator.translate
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.EnumChatFormatting
import java.awt.Color


object GuiChatHook {
	private val mc: Minecraft = Minecraft.getMinecraft()
	private var toggled = false
	private var translateTo = Translator.JAPANESE

	@JvmStatic
	fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val sr = ScaledResolution(mc)
		val fr = mc.fontRendererObj
		val isOn = if (toggled) EnumChatFormatting.GREEN.toString() + "On" else EnumChatFormatting.RED.toString() + "Off"
		val translateText = "Translate: $isOn"
		val toText = "To: $translateTo"

		drawRect(2f, (sr.scaledHeight - 30).toFloat(), (fr.getStringWidth(translateText) + 5).toFloat(), 14f, getColorByInt(Int.MIN_VALUE))
		fr.drawString(translateText, 5, sr.scaledHeight - 27, Color.WHITE.rgb)

		drawRect((2 + fr.getStringWidth(translateText) + 10).toFloat(), (sr.scaledHeight - 30).toFloat(), (fr.getStringWidth(toText) + 5).toFloat(), 14f, getColorByInt(Int.MIN_VALUE))
		fr.drawString(toText, 2 + fr.getStringWidth(translateText) + 10 + 3, sr.scaledHeight - 27, Color.WHITE.rgb)
	}

	@JvmStatic
	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val sr = ScaledResolution(mc)
		val fr = mc.fontRendererObj
		val isOn = if (toggled) EnumChatFormatting.GREEN.toString() + "On" else EnumChatFormatting.RED.toString() + "Off"
		val translateText = "Translate: $isOn"
		val toText = "To: $translateTo"

		if (isInside(mouseX, mouseY, 2.0, (sr.scaledHeight - 30).toDouble(), (fr.getStringWidth(translateText) + 5).toDouble(), 14.0) && mouseButton == 0) {
			toggled = !toggled
		}

		if (isInside(mouseX, mouseY, (2 + fr.getStringWidth(translateText) + 10).toDouble(), (sr.scaledHeight - 30).toDouble(), (fr.getStringWidth(toText) + 5).toDouble(), 14.0) && mouseButton == 0) {

			when (translateTo) {
				Translator.JAPANESE -> {
					translateTo = Translator.ENGLISH
				}
				Translator.ENGLISH -> {
					translateTo = Translator.CHINESE_TRADITIONAL
				}
				Translator.CHINESE_TRADITIONAL -> {
					translateTo = Translator.CHINESE_SIMPLIFIED
				}
				Translator.CHINESE_SIMPLIFIED -> {
					translateTo = Translator.JAPANESE
				}
			}
		}
	}

	private val AUTH_COMMANDS: MutableSet<String?> = HashSet<String?>(mutableListOf<String?>("/login", "/l", "/register", "/reg", "/changepassword", "/changepw", "/unregister", "/auth"))
	private val TARGETED_DM_COMMANDS: MutableSet<String?> = HashSet<String?>(mutableListOf<String?>("/msg", "/tell", "/w", "/whisper", "/pm", "/dm", "/m"))
	private val REPLY_DM_COMMANDS: MutableSet<String?> = HashSet<String?>(mutableListOf<String?>("/r", "/reply"))

	private fun sendChatOnMainThread(text: String) {
		mc.addScheduledTask(Runnable {
			if (mc.ingameGUI != null) {
				mc.ingameGUI.chatGUI.addToSentMessages(text)
			}
			if (mc.thePlayer != null) {
				mc.thePlayer.sendChatMessage(text)
			}
		})
	}

	@JvmStatic
	fun sendTranslatedMessage(message: String?) {
		if (message == null) {
			return
		}
		val trimmed = message.trim { it <= ' ' }
		if (trimmed.isEmpty() || trimmed.startsWith(".soarcmd")) {
			sendChatOnMainThread(message)
			return
		}

		val mod: ChatTranslateMod? = ChatTranslateMod.getInstance()
		val translateCommands = mod != null && mod.getTranslateCommandsSetting().isToggled()
		val translateDms = mod != null && mod.getTranslateDirectMessagesSetting().isToggled()

		var prefix = ""
		var bodyToTranslate: String? = null

		if (trimmed.startsWith("/")) {
			val parts: Array<String?> = trimmed.split("\\s+".toRegex(), limit = 3).toTypedArray()
			val cmd = parts[0]!!.lowercase()

			// Never transmit authentication / password commands to third-party APIs
			if (AUTH_COMMANDS.contains(cmd)) {
				sendChatOnMainThread(message)
				return
			}

			if (TARGETED_DM_COMMANDS.contains(cmd)) {
				if (translateDms && parts.size == 3 && parts[2]!!.isNotEmpty()) {
					prefix = parts[0] + " " + parts[1] + " "
					bodyToTranslate = parts[2]
				}
			} else if (REPLY_DM_COMMANDS.contains(cmd)) {
				if (translateDms) {
					val firstSpace = trimmed.indexOf(' ')
					if (firstSpace > 0 && firstSpace + 1 < trimmed.length) {
						prefix = trimmed.substring(0, firstSpace + 1)
						bodyToTranslate = trimmed.substring(firstSpace + 1)
					}
				}
			} else if (translateCommands) {
				val firstSpace = trimmed.indexOf(' ')
				if (firstSpace > 0 && firstSpace + 1 < trimmed.length) {
					prefix = trimmed.substring(0, firstSpace + 1)
					bodyToTranslate = trimmed.substring(firstSpace + 1)
				}
			}
		} else {
			bodyToTranslate = message
		}

		if (bodyToTranslate == null || bodyToTranslate.trim { it <= ' ' }.isEmpty()) {
			sendChatOnMainThread(message)
			return
		}

		val finalPrefix = prefix
		val finalBody = bodyToTranslate
		val targetLang = translateTo

		runAsync(Runnable {
			var out = message
			try {
				val translated = translate(finalBody, Translator.AUTO_DETECT, targetLang)
				if (translated != null && translated.isNotEmpty()) {
					out = finalPrefix + translated
				}
			} catch (ignored: Exception) {
			}
			sendChatOnMainThread(out)
		})
	}

	@JvmStatic
	fun isToggled(): Boolean {
		return toggled
	}
}
