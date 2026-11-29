package com.shindoclient.management.mods.impl;

import com.mojang.util.UUIDTypeAdapter;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventLocationSkin;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.util.ResourceLocation;

public class SkinProtectMod extends Mod {

	public SkinProtectMod() {
		super(Icons.PERSON_LOCK_24, TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false);
	}
	
	@EventTarget
	public void onLocationSkin(EventLocationSkin event) {
		
		String uuid = UUIDTypeAdapter.fromUUID(event.getPlayerInfo().getGameProfile().getId());
		String pUuid = UUIDTypeAdapter.fromUUID(mc.thePlayer.getGameProfile().getId());
		
		if(uuid.equals(pUuid)) {
			event.setCancelled(true);
			event.setSkin(new ResourceLocation("textures/entity/steve.png"));
		}
	}
}
