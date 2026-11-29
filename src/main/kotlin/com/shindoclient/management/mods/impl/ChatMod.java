package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class ChatMod extends Mod {

	private static ChatMod instance;
	
	private BooleanSetting smoothSetting = new BooleanSetting(TranslateText.SMOOTH, this, true);
	private NumberSetting smoothSpeedSetting = new NumberSetting(TranslateText.SMOOTH_SPEED, this, 4, 1, 10, true);
	private BooleanSetting headSetting = new BooleanSetting(TranslateText.HEAD, this, false);
	
	private BooleanSetting infinitySetting = new BooleanSetting(TranslateText.INFINITY, this, false);
	private BooleanSetting backgroundSetting = new BooleanSetting(TranslateText.BACKGROUND, this, true);
	
	private BooleanSetting compactSetting = new BooleanSetting(TranslateText.COMPACT, this, false);
	
	public ChatMod() {
		super(Icons.CHAT_SETTINGS_24, TranslateText.CHAT, TranslateText.CHAT_DESCRIPTION, ModCategory.OTHER, "betterchatting", false);
		
		instance = this;
	}

	public static ChatMod getInstance() {
		return instance;
	}

	public BooleanSetting getSmoothSetting() {
		return smoothSetting;
	}

	public NumberSetting getSmoothSpeedSetting() {
		return smoothSpeedSetting;
	}

	public BooleanSetting getHeadSetting() {
		return headSetting;
	}

	public BooleanSetting getInfinitySetting() {
		return infinitySetting;
	}

	public BooleanSetting getBackgroundSetting() {
		return backgroundSetting;
	}

	public BooleanSetting getCompactSetting() {
		return compactSetting;
	}
}
