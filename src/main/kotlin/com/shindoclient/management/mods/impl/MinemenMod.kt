package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ServerUtils.isMinemen
import net.minecraft.event.ClickEvent
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.util.IChatComponent

class MinemenMod: Mod(Lucide.CircleQuestionMark, TranslateText.MINEMEN, TranslateText.MINEMEN_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val autoPlaySetting = BooleanSetting(TranslateText.AUTO_PLAY, this, false)

	private fun hasRequeueClickEvent(component: IChatComponent?): Boolean {
		if (component == null) {
			return false
		}
		val style = component.chatStyle
		if (style != null) {
			val clickEvent = style.chatClickEvent
			if (clickEvent != null && clickEvent.action == ClickEvent.Action.RUN_COMMAND && clickEvent.value != null && clickEvent.value.startsWith("/requeue")) {
				return true
			}
		}
		for (sibling in component.siblings) {
			if (hasRequeueClickEvent(sibling)) {
				return true
			}
		}
		return false
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (autoPlaySetting.isToggled() && isMinemen() && event.packet is S02PacketChat) {
			val chatPacket = event.packet as S02PacketChat
			if (hasRequeueClickEvent(chatPacket.chatComponent)) {
				mc.addScheduledTask(Runnable {
					if (mc.thePlayer != null) {
						mc.thePlayer.sendChatMessage("/requeue")
					}
				})
			}
		}
	}
}
