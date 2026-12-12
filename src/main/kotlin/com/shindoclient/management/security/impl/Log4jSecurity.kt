package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.network.play.server.S29PacketSoundEffect
import java.util.regex.Pattern

class Log4jSecurity: SecurityFeature() {
	private val pattern: Pattern = Pattern.compile(".*\\$\\{[^}]*}.*")

	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S29PacketSoundEffect) {
			val sound = this.packet as S29PacketSoundEffect
			val name = sound.soundName

			if (pattern.matcher(name).matches()) {
				this.isCancelled = true
			}
		}

		if (this.packet is S02PacketChat) {
			val chat = (this.packet as S02PacketChat)
			val component = chat.chatComponent

			if (pattern.matcher(component.unformattedText).matches() || pattern.matcher(component.formattedText).matches()) {
				this.isCancelled = true
			}
		}
	}

	@EventTarget
	fun EventSendChat.onChat() {
		if (pattern.matcher(this.message).matches()) {
			this.isCancelled = true
		}
	}
}
