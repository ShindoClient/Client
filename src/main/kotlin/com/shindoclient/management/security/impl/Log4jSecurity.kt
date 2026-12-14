package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.network.play.server.S29PacketSoundEffect
import net.minecraft.network.play.server.S40PacketDisconnect
import net.minecraft.network.play.server.S45PacketTitle
import net.minecraft.util.IChatComponent
import java.util.regex.Pattern

class Log4jSecurity: SecurityFeature() {
	private val PATTERN: Pattern = Pattern.compile("\\$\\{[^}]*}")

	private fun isExploit(s: String?): Boolean {
		return s != null && (PATTERN.matcher(s).find() || s.contains("\${"))
	}

	private fun isExploit(component: IChatComponent?): Boolean {
		if (component == null) {
			return false
		}
		return isExploit(component.unformattedText) || isExploit(component.formattedText)
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S29PacketSoundEffect) {
			val sound = event.packet as S29PacketSoundEffect
			if (isExploit(sound.soundName)) {
				event.isCancelled = true
			}
		} else if (event.packet is S02PacketChat) {
			val chat = event.packet as S02PacketChat
			if (isExploit(chat.chatComponent)) {
				event.isCancelled = true
			}
		} else if (event.packet is S45PacketTitle) {
			val title = event.packet as S45PacketTitle
			if (isExploit(title.message)) {
				event.isCancelled = true
			}
		} else if (event.packet is S40PacketDisconnect) {
			val disconnect = event.packet as S40PacketDisconnect
			if (isExploit(disconnect.reason)) {
				event.isCancelled = true
			}
		}
	}

	@EventTarget
	fun onChat(event: EventSendChat) {
		if (isExploit(event.message)) {
			event.isCancelled = true
		}
	}
}
