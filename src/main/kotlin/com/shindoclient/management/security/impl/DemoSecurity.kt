package com.shindoclient.management.security.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventReceivePacket;
import com.shindoclient.management.security.SecurityFeature;
import net.minecraft.network.play.server.S2BPacketChangeGameState;

public class DemoSecurity extends SecurityFeature {

	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
		if(event.getPacket() instanceof S2BPacketChangeGameState) {
			
			S2BPacketChangeGameState state = ((S2BPacketChangeGameState) event.getPacket());
			
			if(state.getGameState() == 5 && state.func_149137_d() == 0) {
				event.setCancelled(true);
			}
		}
	}
}