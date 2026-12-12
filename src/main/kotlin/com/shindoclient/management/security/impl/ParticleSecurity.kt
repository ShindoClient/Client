package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S2APacketParticles
import kotlin.math.abs
import kotlin.math.min

class ParticleSecurity: SecurityFeature() {
	private var particles = 0

	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S2APacketParticles) {
			val particle = (this.packet as S2APacketParticles)

			particles += particle.particleCount
			particles -= 6
			particles = min(particles, 150)

			if (particles > 100 || particle.particleCount < 1 || abs(particle.particleCount) > 20 || particle.particleSpeed < 0 || particle.particleSpeed > 1000) {
				this.isCancelled = true
			}
		}
	}
}
