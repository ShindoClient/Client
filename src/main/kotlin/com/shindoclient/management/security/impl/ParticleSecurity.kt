package com.shindoclient.management.security.impl

import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S2APacketParticles
import com.shindoclient.events.EventTarget
import kotlin.math.abs
import kotlin.math.min

class ParticleSecurity : SecurityFeature() {
    private var particles = 0

    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S2APacketParticles) {
            val particle = (event.getPacket() as S2APacketParticles)

            particles += particle.getParticleCount()
            particles -= 6
            particles = min(particles, 150)

            if (particles > 100 || particle.getParticleCount() < 1 || abs(particle.getParticleCount()) > 20 || particle.getParticleSpeed() < 0 || particle.getParticleSpeed() > 1000) {
                event.setCancelled(true)
            }
        }
    }
}
