package com.shindoclient.management.security.impl

import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S2BPacketChangeGameState
import com.shindoclient.events.EventTarget

class DemoSecurity : SecurityFeature() {
    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S2BPacketChangeGameState) {
            val state = (event.getPacket() as S2BPacketChangeGameState)

            if (state.getGameState() == 5 && state.func_149137_d() == 0f) {
                event.setCancelled(true)
            }
        }
    }
}