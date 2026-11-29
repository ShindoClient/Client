package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class UHCOverlayMod extends Mod {

	private static UHCOverlayMod instance;
	
	private NumberSetting goldIngotScaleSetting = new NumberSetting(TranslateText.GOLD_INGOT_SCALE, this, 1.5F, 1.0F, 5.0F, false);
	private NumberSetting goldNuggetScaleSetting = new NumberSetting(TranslateText.GOLD_NUGGET_SCALE, this, 1.5F, 1.0F, 5.0F, false);
	private NumberSetting goldOreScaleSetting = new NumberSetting(TranslateText.GOLD_ORE_SCALE, this, 1.5F, 1.0F, 5.0F, false);
	private NumberSetting goldAppleScaleSetting = new NumberSetting(TranslateText.GOLD_APPLE_SCALE, this, 1.5F, 1.0F, 5.0F, false);
	private NumberSetting skullScaleSetting = new NumberSetting(TranslateText.SKULL_SCALE, this, 1.5F, 1.0F, 5.0F, false);
	
	public UHCOverlayMod() {
		super(Icons.FOOD_APPLE_24, TranslateText.UHC_OVERLAY, TranslateText.UHC_OVERLAY_DESCRIPTION, ModCategory.RENDER, "", false);
		
		instance = this;
	}

	public static UHCOverlayMod getInstance() {
		return instance;
	}

	public NumberSetting getGoldIngotScaleSetting() {
		return goldIngotScaleSetting;
	}

	public NumberSetting getGoldNuggetScaleSetting() {
		return goldNuggetScaleSetting;
	}

	public NumberSetting getGoldOreScaleSetting() {
		return goldOreScaleSetting;
	}

	public NumberSetting getGoldAppleScaleSetting() {
		return goldAppleScaleSetting;
	}

	public NumberSetting getSkullScaleSetting() {
		return skullScaleSetting;
	}
}
