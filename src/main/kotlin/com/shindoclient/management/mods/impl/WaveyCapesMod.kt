package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.management.nanovg.font.Icons;

public class WaveyCapesMod extends Mod {

	private static WaveyCapesMod instance;
	
	private NumberSetting gravitySetting = new NumberSetting(TranslateText.GRAVITY, this, 15, 2, 30, false);
	private ComboSetting movementSetting = new ComboSetting(TranslateText.MOVEMENT, this, TranslateText.BASIC, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.VANILLA), new Option(TranslateText.BASIC))));
			
	private ComboSetting styleSetting = new ComboSetting(TranslateText.STYLE, this, TranslateText.SMOOTH, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.BLOCKY), new Option(TranslateText.SMOOTH))));
	
	private ComboSetting modeSetting = new ComboSetting(TranslateText.MODE, this, TranslateText.WAVES, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.NONE), new Option(TranslateText.WAVES))));
	
	private NumberSetting heightMultiplierSetting = new NumberSetting(TranslateText.HEIGHT_MULTIPLIER, this, 6, 2, 10, true);
	
	public WaveyCapesMod() {
		super(Icons.STREAM_24, TranslateText.WAVEY_CAPES, TranslateText.WAVEY_CAPES_DESCRIPTION, ModCategory.RENDER, "clothcapesoftfabriccloak", false);
		
		instance = this;
	}
	
	@Override
	public void onEnable() {
		super.onEnable();
		
		if(MoBendsMod.getInstance().isToggled()) {
			MoBendsMod.getInstance().setToggled(false);
		}
	}

	public static WaveyCapesMod getInstance() {
		return instance;
	}

	public NumberSetting getGravitySetting() {
		return gravitySetting;
	}

	public ComboSetting getMovementSetting() {
		return movementSetting;
	}

	public ComboSetting getStyleSetting() {
		return styleSetting;
	}

	public ComboSetting getModeSetting() {
		return modeSetting;
	}

	public NumberSetting getHeightMultiplierSetting() {
		return heightMultiplierSetting;
	}
}
