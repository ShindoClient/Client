package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.network.play.server.S02PacketChat

class MinemenMod: Mod(Lucide.CircleQuestionMark, TranslateText.MINEMEN, TranslateText.MINEMEN_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val autoPlaySetting = BooleanSetting(TranslateText.AUTO_PLAY, this, false)

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (autoPlaySetting.isToggled() && event.packet is S02PacketChat) {
			val chatPacket = event.packet as S02PacketChat
			val raw = chatPacket.chatComponent.toString()

			if (raw.contains("clickEvent=ClickEvent{action=RUN_COMMAND, value='/requeue")) {
				mc.thePlayer.sendChatMessage("/requeue")
			}
		}
	}
}
