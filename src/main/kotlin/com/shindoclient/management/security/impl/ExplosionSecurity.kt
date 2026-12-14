package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S27PacketExplosion
import java.lang.Float.isFinite

import kotlin.Boolean
import kotlin.Byte
import kotlin.compareTo
import kotlin.math.abs

class ExplosionSecurity: SecurityFeature() {
	private fun isInvalidMotion(value: Float): Boolean {
		return !isFinite(value) || abs(value) >= Byte.MAX_VALUE
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S27PacketExplosion) {
			val explosion = event.packet as S27PacketExplosion

			val motionX = explosion.func_149149_c()
			val motionY = explosion.func_149144_d()
			val motionZ = explosion.func_149147_e()
			val strength = explosion.strength

			if (isInvalidMotion(motionX) || isInvalidMotion(motionY) || isInvalidMotion(motionZ) || !isFinite(strength) || strength < 0.0f || strength > Byte.MAX_VALUE) {
				event.isCancelled = true
			}
		}
	}
}
