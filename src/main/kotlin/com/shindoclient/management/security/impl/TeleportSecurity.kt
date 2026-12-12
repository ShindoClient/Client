package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S08PacketPlayerPosLook
import kotlin.math.abs

class TeleportSecurity: SecurityFeature() {
	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S08PacketPlayerPosLook) {
			val pos = (this.packet as S08PacketPlayerPosLook)

			if (abs(pos.x) > 1E+9 || abs(pos.y) > 1E+9 || abs(pos.z) > 1E+9) {
				this.isCancelled = true
			}
		}
	}
}
