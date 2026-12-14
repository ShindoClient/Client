package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.event.ClickEvent
import net.minecraft.event.HoverEvent
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatStyle
import net.minecraft.util.EnumChatFormatting
import net.minecraft.util.ResourceLocation


class ChatTranslateMod: Mod(Lucide.Languages, TranslateText.CHAT_TRANSLATE, TranslateText.CHAT_TRANSLATE_DESCRIPTION, ModCategory.OTHER, "", false) {
	// todo: fix since microsoft killed their api

	private val languageSetting = ComboSetting(TranslateText.LANGUAGE, this, TranslateText.JAPANESE, arrayListOf(Option(TranslateText.JAPANESE), Option(TranslateText.ENGLISH), Option(TranslateText.CHINESE), Option(TranslateText.POLISH)))
	private val translateCommandsSetting = BooleanSetting(TranslateText.TRANSLATE_COMMANDS, this, false)
	private val translateDirectMessagesSetting = BooleanSetting(TranslateText.TRANSLATE_DIRECT_MESSAGES, this, false)

	init {
		instance = this
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S02PacketChat) {
			val chatPacket = event.packet as S02PacketChat
			val component = chatPacket.chatComponent ?: return
			val chatMessage = component.unformattedText

			if (chatMessage.replace(" ".toRegex(), "").isEmpty() || chatPacket.type.toInt() == 2) {
				return
			}

			val translate = ChatComponentText(" [" + '\u270E'.toString() + "]").setChatStyle(ChatStyle().setColor(EnumChatFormatting.GREEN)
				.setChatClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, ".shindocmd translate $chatMessage"))
				.setChatHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, ChatComponentText(TranslateText.CLICK_TO_TRANSLATE.getText()))))
			val finalComponent = component.appendSibling(translate)

			event.isCancelled = true

			mc.addScheduledTask(Runnable {
				if (mc.ingameGUI != null) {
					mc.ingameGUI.chatGUI.printChatMessage(finalComponent)
				}
			})
		}
	}

	private val UNAVAILABLE_ICON = ResourceLocation("shindo/UI/notification_fail_warning_image.png")

	override fun onEnable() {
		super.onEnable()
		val notificationManager = Shindo.getInstance().getNotificationManager()
		if (notificationManager != null) {
			notificationManager.post(TranslateText.CHAT_TRANSLATE.getText(), "Chat Translate is temporarily unavailable.", UNAVAILABLE_ICON)
		}
		this.setToggled(false)
	}

	fun getLanguageSetting(): ComboSetting {
		return languageSetting
	}

	fun getTranslateCommandsSetting(): BooleanSetting {
		return translateCommandsSetting
	}

	fun getTranslateDirectMessagesSetting(): BooleanSetting {
		return translateDirectMessagesSetting
	}
	companion object {
		private var instance: ChatTranslateMod? = null

		@JvmStatic
		fun getInstance(): ChatTranslateMod? {
			return instance
		}
	}
}
