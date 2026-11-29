package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;

public class MinimalViewBobbingMod extends Mod {

	private static MinimalViewBobbingMod instance;
	
	public MinimalViewBobbingMod() {
		super(Icons.DATA_SUNBURST_24, TranslateText.MINIMAL_VIEW_BOBBING, TranslateText.MINIMAL_VIEW_BOBBING_DESCRIPTION, ModCategory.RENDER, "", false);
		
		instance = this;
	}

	public static MinimalViewBobbingMod getInstance() {
		return instance;
	}
}
