package com.shindoclient.management.command.impl

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.command.Command
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.ChatTranslateMod
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.translate.Translator
import net.minecraft.util.ChatComponentText
import net.minecraft.util.EnumChatFormatting


class TranslateCommand: Command("translate") {
	private var to: String? = Translator.JAPANESE

	override fun onCommand(message: String) {
		val setting = ChatTranslateMod.getInstance()!!.getLanguageSetting()
		val option: Option = setting.getOption()

		if (option.getTranslate() == TranslateText.JAPANESE) {
			to = Translator.JAPANESE
		} else if (option.getTranslate() == TranslateText.ENGLISH) {
			to = Translator.ENGLISH
		} else if (option.getTranslate() == TranslateText.CHINESE) {
			to = Translator.CHINESE_SIMPLIFIED
		} else if (option.getTranslate() == TranslateText.POLISH) {
			to = Translator.POLISH
		}

		runAsync(Runnable {
			try {
				mc.ingameGUI.chatGUI.printChatMessage(ChatComponentText(EnumChatFormatting.GREEN.toString() + "[Translate] " + EnumChatFormatting.WHITE + Translator.translate(message, Translator.AUTO_DETECT, to)))
			} catch (e: Exception) {
				ShindoLogger.error("Failed translate", e)
			}
		})
	}
}