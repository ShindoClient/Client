package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.util.ChatComponentText
import net.minecraft.util.EnumChatFormatting
import com.shindoclient.events.impl.EventReceivePacket
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.util.ChatStyle
import net.minecraft.event.ClickEvent
import net.minecraft.event.HoverEvent
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.util.ArrayList
import java.util.Arrays

class ChatTranslateMod : Mod(Icons.TRANSLATE_24, TranslateText.CHAT_TRANSLATE, TranslateText.CHAT_TRANSLATE_DESCRIPTION, ModCategory.OTHER, "", false) {
    val languageSetting: ComboSetting = ComboSetting(TranslateText.LANGUAGE, this, TranslateText.JAPANESE, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.JAPANESE), Option(TranslateText.ENGLISH), Option(TranslateText.CHINESE), Option(TranslateText.POLISH))))

    init {
        instance = this
    }

    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S02PacketChat) {
            val chatPacket = event.getPacket() as S02PacketChat
            val translate = ChatComponentText(" [" + '\u270E'.toString() + "]").setChatStyle(ChatStyle().setColor(EnumChatFormatting.GREEN)
                .setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd translate " + chatPacket.getChatComponent().getUnformattedText()))
                .setChatHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, ChatComponentText(TranslateText.CLICK_TO_TRANSLATE.getText()))))
            val chatMessage = chatPacket.getChatComponent().getUnformattedText()

            if (chatMessage.replace(" ".toRegex(), "").isEmpty() || chatPacket.getType().toInt() == 2) {
                return
            }

            event.setCancelled(true)

            mc.ingameGUI.getChatGUI().printChatMessage(chatPacket.getChatComponent().appendSibling(translate))
        }
    }

    companion object {
        @JvmField val instance: ChatTranslateMod?
    }
}
