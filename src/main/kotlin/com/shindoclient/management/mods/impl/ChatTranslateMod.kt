package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.event.ClickEvent
import net.minecraft.event.HoverEvent
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatStyle
import net.minecraft.util.EnumChatFormatting
import java.util.*


class ChatTranslateMod: Mod(Lucide.Languages, TranslateText.CHAT_TRANSLATE, TranslateText.CHAT_TRANSLATE_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val languageSetting = ComboSetting(TranslateText.LANGUAGE, this, TranslateText.JAPANESE, ArrayList(listOf(Option(TranslateText.JAPANESE), Option(TranslateText.ENGLISH), Option(TranslateText.CHINESE), Option(TranslateText.POLISH))))

	init {
		instance = this
	}

	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S02PacketChat) {
			val chatPacket = this.packet as S02PacketChat
			val translate = ChatComponentText(" [" + '\u270E'.toString() + "]").setChatStyle(ChatStyle().setColor(EnumChatFormatting.GREEN)
				.setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd translate " + chatPacket.chatComponent.unformattedText))
				.setChatHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, ChatComponentText(TranslateText.CLICK_TO_TRANSLATE.getText()))))
			val chatMessage = chatPacket.chatComponent.unformattedText

			if (chatMessage.replace(" ".toRegex(), "").isEmpty() || chatPacket.type.toInt() == 2) {
				return
			}

			this.isCancelled = true

			mc.ingameGUI.chatGUI.printChatMessage(chatPacket.chatComponent.appendSibling(translate))
		}
	}

	fun getLanguageSetting(): ComboSetting {
		return languageSetting
	}

	companion object {
		private var instance: ChatTranslateMod? = null

		fun getInstance(): ChatTranslateMod? {
			return instance
		}
	}
}
