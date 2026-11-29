package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class AnimationsMod extends Mod {

	private static AnimationsMod instance;
	
	private BooleanSetting blockHitSetting = new BooleanSetting(TranslateText.BLOCK_HIT, this, true);
	private BooleanSetting pushingSetting = new BooleanSetting(TranslateText.PUSHING, this, true);
	private BooleanSetting pushingParticleSetting = new BooleanSetting(TranslateText.PUSHING_PARTICLES, this, true);
	private BooleanSetting sneakSetting = new BooleanSetting(TranslateText.SNEAK, this, true);
	private BooleanSetting smoothSneakSetting = new BooleanSetting(TranslateText.SNEAKSMOOTH, this, false);
	private NumberSetting smoothSneakSpeedSetting = new NumberSetting(TranslateText.SMOOTH_SPEED, this, 6, 0.5, 20, false);
	private BooleanSetting healthSetting = new BooleanSetting(TranslateText.HEALTH, this, true);
	
	private BooleanSetting armorDamageSetting = new BooleanSetting(TranslateText.ARMOR_DAMAGE, this, false);
	private BooleanSetting itemSwitchSetting = new BooleanSetting(TranslateText.ITEM_SWITCH, this, false);
	private BooleanSetting rodSetting = new BooleanSetting(TranslateText.ROD, this, false);

	public AnimationsMod() {
		super(Icons.FAST_ACCELERATION_24,TranslateText.OLD_ANIMATION, TranslateText.OLD_ANIMATION_DESCRIPTION, ModCategory.RENDER, "oldoam1.7smoothsneak", false);
		
		instance = this;
	}

	public static AnimationsMod getInstance() {
		return instance;
	}

	public BooleanSetting getBlockHitSetting() {
		return blockHitSetting;
	}

	public BooleanSetting getPushingSetting() {
		return pushingSetting;
	}

	public BooleanSetting getPushingParticleSetting() {
		return pushingParticleSetting;
	}

	public BooleanSetting getSneakSetting() {
		return sneakSetting;
	}

	public BooleanSetting getSmoothSneakSetting() { return smoothSneakSetting; }

	public float getSmoothSneakSpeedSetting() { return smoothSneakSpeedSetting.getValueFloat(); }

	public BooleanSetting getHealthSetting() {
		return healthSetting;
	}

	public BooleanSetting getArmorDamageSetting() {
		return armorDamageSetting;
	}

	public BooleanSetting getItemSwitchSetting() {
		return itemSwitchSetting;
	}

	public BooleanSetting getRodSetting() {
		return rodSetting;
	}
}
