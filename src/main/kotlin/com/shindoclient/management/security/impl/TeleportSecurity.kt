package com.shindoclient.management.security.impl

import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S08PacketPlayerPosLook
import com.shindoclient.events.EventTarget
import kotlin.math.abs

class TeleportSecurity : SecurityFeature() {
    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S08PacketPlayerPosLook) {
            val pos = (event.getPacket() as S08PacketPlayerPosLook)

            if (abs(pos.getX()) > 1E+9 || abs(pos.getY()) > 1E+9 || abs(pos.getZ()) > 1E+9) {
                event.setCancelled(true)
            }
        }
    }
}
