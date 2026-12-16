package com.shindoclient.management.addon.event

import com.shindoclient.addon.api.event.ChatReceiveEvent
import com.shindoclient.addon.api.event.ChatSendEvent
import com.shindoclient.addon.api.event.KeyEvent
import com.shindoclient.addon.api.event.ServerJoinEvent
import com.shindoclient.addon.api.event.ServerLeaveEvent
import com.shindoclient.addon.api.event.TickEvent
import com.shindoclient.addon.api.event.WorldLoadEvent
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventJoinServer
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.impl.EventLeaveServer
import com.shindoclient.events.impl.EventLoadWorld
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.addon.AddonManager
import com.shindoclient.management.addon.command.AddonCommandRegistry
import net.minecraft.network.play.server.S02PacketChat
import net.minecraft.util.StringUtils

/** Translates client events into API events. The only listener addons add to the client event system. */
class AddonEventBridge(private val manager: AddonManager, private val commands: AddonCommandRegistry) {

	@EventTarget
	fun onTick(event: EventTick) = manager.post(TickEvent())

	@EventTarget
	fun onKey(event: EventKey) = manager.post(KeyEvent(event.keyCode))

	@EventTarget
	fun onWorldLoad(event: EventLoadWorld) = manager.post(WorldLoadEvent())

	@EventTarget
	fun onJoinServer(event: EventJoinServer) = manager.post(ServerJoinEvent(event.ip))

	@EventTarget
	fun onLeaveServer(event: EventLeaveServer) = manager.post(ServerLeaveEvent())

	@EventTarget
	fun onSendChat(event: EventSendChat) {
		if (commands.run(event.message)) {
			event.isCancelled = true
			return
		}

		val apiEvent = ChatSendEvent(event.message)
		manager.post(apiEvent)
		if (apiEvent.isCancelled) event.isCancelled = true
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		val packet = event.packet as? S02PacketChat ?: return
		val text = packet.chatComponent?.unformattedText ?: return

		val apiEvent = ChatReceiveEvent(StringUtils.stripControlCodes(text))
		manager.post(apiEvent)
		if (apiEvent.isCancelled) event.isCancelled = true
	}
}
