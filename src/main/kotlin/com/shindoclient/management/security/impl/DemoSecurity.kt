package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S2BPacketChangeGameState

class DemoSecurity: SecurityFeature() {
	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S2BPacketChangeGameState) {
			val state = (this.packet as S2BPacketChangeGameState)

			if (state.gameState == 5 && state.func_149137_d() == 0f) {
				this.isCancelled = true
			}
		}
	}
}