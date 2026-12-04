package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S27PacketExplosion

class ExplosionSecurity: SecurityFeature() {
	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S27PacketExplosion) {
			val explosion = (event.packet as S27PacketExplosion)

			if (explosion.func_149149_c() >= Byte.MAX_VALUE || explosion.func_149144_d() >= Byte.MAX_VALUE || explosion.func_149149_c() >= Byte.MAX_VALUE) {
				event.isCancelled = true
			}
		}
	}
}
