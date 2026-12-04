package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class FemaleGenderMod: Mod(Lucide.BALLOON_24, TranslateText.FEMALE_GENDER, TranslateText.FEMALE_GENDER_DESCRIPTION, ModCategory.PLAYER, "boobs", false) {
	init {
		instance = this
	}

	companion object {
		@JvmField val instance: FemaleGenderMod?
	}
}
