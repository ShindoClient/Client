package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventUpdate;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class ClearGlassMod extends Mod {
	
	private static ClearGlassMod instance;

	private BooleanSetting normalSetting = new BooleanSetting(TranslateText.NORMAL, this, true);
	private BooleanSetting stainedSetting = new BooleanSetting(TranslateText.STAINED, this, true);
	
	private boolean prevNormal, prevStained;
	
	public ClearGlassMod() {
		super(Icons.SLIDE_ERASER_24, TranslateText.CLEAR_GLASS, TranslateText.CLEAR_GLASS_DESCRIPTION, ModCategory.RENDER, "", false);
		
		instance = this;
	}

	@EventTarget
	public void onUpdate(EventUpdate event) {
		
		if(prevNormal != normalSetting.isToggled()) {
			prevNormal = normalSetting.isToggled();
			mc.renderGlobal.loadRenderers();
		}
		
		if(prevStained != stainedSetting.isToggled()) {
			prevStained = stainedSetting.isToggled();
			mc.renderGlobal.loadRenderers();
		}
	}
	
	@Override
	public void onEnable() {
		prevNormal = normalSetting.isToggled();
		prevStained = stainedSetting.isToggled();
		super.onEnable();
		mc.renderGlobal.loadRenderers();
	}
	
	@Override
	public void onDisable() {
		super.onDisable();
		mc.renderGlobal.loadRenderers();
	}
	
	public static ClearGlassMod getInstance() {
		return instance;
	}

	public BooleanSetting getNormalSetting() {
		return normalSetting;
	}

	public BooleanSetting getStainedSetting() {
		return stainedSetting;
	}
}
