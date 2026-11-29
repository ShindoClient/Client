package com.shindoclient;

import com.shindoclient.events.impl.*;
import org.apache.commons.lang3.StringUtils;

import com.shindoclient.gui.modmenu.GuiModMenu;
import com.shindoclient.management.cape.CapeManager;
import com.shindoclient.management.cape.impl.Cape;
import com.shindoclient.events.EventTarget;
import com.shindoclient.management.profile.Profile;
import com.shindoclient.utils.OptifineUtils;
import com.shindoclient.utils.TargetUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.util.ResourceLocation;

public class ShindoHandler {

	private Minecraft mc = Minecraft.getMinecraft();
	
	private Shindo instance;
	
	private String prevOfflineName;
	private ResourceLocation offlineSkin;
	
	public ShindoHandler() {
		instance = Shindo.getInstance();
	}
	
	@EventTarget
	public void onTick(EventTick event) {
		OptifineUtils.disableFastRender();
	}
	
	@EventTarget
	public void onJoinServer(EventJoinServer event) {
		for(Profile p : instance.getProfileManager().getProfiles()) {
			if(!p.getServerIp().isEmpty() && StringUtils.containsIgnoreCase(event.getIp(), p.getServerIp())) {
				instance.getModManager().disableAll();
				instance.getProfileManager().load(p.getJsonFile());
				break;
			}
		}

		instance.getRestrictedMod().joinServer(event.getIp());
	}

	@EventTarget
	public void onLoadWorld(EventLoadWorld event) {
		instance.getRestrictedMod().joinWorld();
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		TargetUtils.onUpdate();
	}
	
	@EventTarget
	public void onClickMouse(EventClickMouse event) {
        if (mc.gameSettings.keyBindTogglePerspective.isPressed()) {
            mc.gameSettings.thirdPersonView = (mc.gameSettings.thirdPersonView + 1) % 3;
            mc.renderGlobal.setDisplayListEntitiesDirty();
        }
	}
	
	@EventTarget
	public void onReceivePacket(EventReceivePacket event) {
    	if(event.getPacket() instanceof S2EPacketCloseWindow && mc.currentScreen instanceof GuiModMenu) {
    		event.setCancelled(true);
    	}
	}
	
	@EventTarget
	public void onCape(EventLocationCape event) {
		
		CapeManager capeManager = instance.getCapeManager();
		
		if(event.getPlayerInfo() != null && event.getPlayerInfo().getGameProfile().getId().equals(mc.thePlayer.getGameProfile().getId())) {
			
			Cape currentCape = capeManager.getCurrentCape();
			
			if(!currentCape.equals(capeManager.getCapeByName("None"))) {
				event.setCancelled(true);
				event.setCape(currentCape.getCape());
			}
		}
	}
}
