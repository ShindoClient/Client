package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.management.nanovg.font.Icons;

public class InventoryMod extends Mod {

	private static InventoryMod instance;

	private BooleanSetting animationSetting = new BooleanSetting(TranslateText.ANIMATION, this, false);
	private ComboSetting animationTypeSetting = new ComboSetting(TranslateText.ANIMATION_TYPE, this, TranslateText.NORMAL, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.NORMAL), new Option(TranslateText.BACKIN))));
	private BooleanSetting backgroundSetting = new BooleanSetting(TranslateText.BACKGROUND, this, true);
	private BooleanSetting preventPotionShiftSetting = new BooleanSetting(TranslateText.PREVENT_POTION_SHIFT, this, true);
	private BooleanSetting particleSetting = new BooleanSetting(TranslateText.PARTICLE, this, false);
	
	public InventoryMod() {
		super(Icons.GRID_24, TranslateText.INVENTORY, TranslateText.INVENTORY_DESCRIPTION, ModCategory.OTHER, "", false);
		
		instance = this;
	}

	public static InventoryMod getInstance() {
		return instance;
	}

	public BooleanSetting getAnimationSetting() {
		return animationSetting;
	}

	public ComboSetting getAnimationTypeSetting() {
		return animationTypeSetting;
	}

	public BooleanSetting getBackgroundSetting() {
		return backgroundSetting;
	}

	public BooleanSetting getPreventPotionShiftSetting() {
		return preventPotionShiftSetting;
	}

	public BooleanSetting getParticleSetting() {
		return particleSetting;
	}
}
