package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.network.play.server.S29PacketSoundEffect
import java.util.regex.Pattern

class Log4jSecurity: SecurityFeature() {
	private val pattern: Pattern = Pattern.compile(".*\\$\\{[^}]*\\}.*")

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S29PacketSoundEffect) {
			val sound = event.packet as S29PacketSoundEffect
			val name = sound.soundName

			if (pattern.matcher(name).matches()) {
				event.isCancelled = true
			}
		}

		if (event.packet is S02PacketChat) {
			val chat = (event.packet as S02PacketChat)
			val component = chat.chatComponent

			if (pattern.matcher(component.unformattedText).matches() || pattern.matcher(component.formattedText).matches()) {
				event.isCancelled = true
			}
		}
	}

	@EventTarget
	fun onChat(event: EventSendChat) {
		if (pattern.matcher(event.message).matches()) {
			event.isCancelled = true
		}
	}
}
