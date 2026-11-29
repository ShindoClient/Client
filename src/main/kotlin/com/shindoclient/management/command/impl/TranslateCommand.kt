package com.shindoclient.management.command.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.utils.Multithreading
import com.shindoclient.logger.ShindoLogger
import net.minecraft.util.ChatComponentText
import net.minecraft.util.EnumChatFormatting
import com.shindoclient.management.mods.impl.ChatTranslateMod
import com.shindoclient.management.command.Command
import com.shindoclient.utils.translate.Translator
import java.lang.Exception

class TranslateCommand : Command("translate") {
    private var to = Translator.JAPANESE

    override fun onCommand(message: String?) {
        val setting: ComboSetting = ChatTranslateMod.Companion.getInstance().getLanguageSetting()
        val option = setting.getOption()

        if (option.getTranslate() == TranslateText.JAPANESE) {
            to = Translator.JAPANESE
        } else if (option.getTranslate() == TranslateText.ENGLISH) {
            to = Translator.ENGLISH
        } else if (option.getTranslate() == TranslateText.CHINESE) {
            to = Translator.CHINESE_SIMPLIFIED
        } else if (option.getTranslate() == TranslateText.POLISH) {
            to = Translator.POLISH
        }

        val text = message

        Multithreading.runAsync(Runnable {
            try {
                mc.ingameGUI.getChatGUI()
                    .printChatMessage(ChatComponentText(EnumChatFormatting.GREEN.toString() + "[Translate] " + EnumChatFormatting.WHITE + Translator.translate(text, Translator.AUTO_DETECT, to)))
            } catch (e: Exception) {
                ShindoLogger.error("Failed translate", e)
            }
        })
    }
}
