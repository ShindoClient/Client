package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventHurtCamera;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class MinimalDamageShakeMod extends Mod {

	private NumberSetting intensitySetting = new NumberSetting(TranslateText.INTENSITY, this, 0, 0, 100, true);
	
	public MinimalDamageShakeMod() {
		super(Icons.PHONE_SHAKE_24, TranslateText.MINIMAL_DAMAGE_SHAKE, TranslateText.MINIMAL_DAMAGE_SHAKE_DESCRIPTION, ModCategory.RENDER, "nohurtcam", false);
	}

	@EventTarget
	public void onHurtCamera(EventHurtCamera event) {
		event.setIntensity(intensitySetting.getValueFloat() / 100F);
	}
}
