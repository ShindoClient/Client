package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;

public class NametagMod extends Mod {

	private static NametagMod instance;
	
	public NametagMod() {
		super(Icons.TAG_QUESTION_MARK_24, TranslateText.NAMETAG, TranslateText.NAMETAG_DESCRIPTION, ModCategory.PLAYER, "", false);
		
		instance = this;
	}

	public static NametagMod getInstance() {
		return instance;
	}
}
