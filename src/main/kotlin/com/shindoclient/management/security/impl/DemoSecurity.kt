package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S2BPacketChangeGameState

class DemoSecurity: SecurityFeature() {
	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S2BPacketChangeGameState) {
			val state = (event.packet as S2BPacketChangeGameState)

			if (state.gameState == 5 && state.func_149137_d() == 0f) {
				event.isCancelled = true
			}
		}
	}
}