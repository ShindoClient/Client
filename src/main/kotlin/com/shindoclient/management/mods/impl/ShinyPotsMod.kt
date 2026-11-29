package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;

public class ShinyPotsMod extends Mod {

	private static ShinyPotsMod instance;
	
	public ShinyPotsMod() {
		super(Icons.DRINK_BEER_24, TranslateText.SHINY_POTS, TranslateText.SHINY_POTS_DESCRIPTION, ModCategory.RENDER, "", false);
		
		instance = this;
	}

	public static ShinyPotsMod getInstance() {
		return instance;
	}
}
