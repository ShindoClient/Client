package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;

public class FemaleGenderMod extends Mod {

	private static FemaleGenderMod instance;

	public FemaleGenderMod() {
		super(Icons.BALLOON_24, TranslateText.FEMALE_GENDER, TranslateText.FEMALE_GENDER_DESCRIPTION, ModCategory.PLAYER, "boobs", false);
		instance = this;
	}

	public static FemaleGenderMod getInstance() {
		return instance;
	}
}
