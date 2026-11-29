package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class SlowSwingMod extends Mod {

	private static SlowSwingMod instance;
	
	private NumberSetting delaySetting = new NumberSetting(TranslateText.DELAY, this, 14, 2, 20, true);
	
	public SlowSwingMod() {
		super(Icons.ANIMAL_TURTLE_24, TranslateText.SLOW_SWING, TranslateText.SLOW_SWING_DESCRIPTION, ModCategory.PLAYER, "", false);
		
		instance = this;
	}

	public static SlowSwingMod getInstance() {
		return instance;
	}

	public NumberSetting getDelaySetting() {
		return delaySetting;
	}
}
