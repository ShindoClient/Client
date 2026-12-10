package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class DamageTiltMod: Mod(Lucide.SquareUser, TranslateText.DAMAGE_TILT, TranslateText.DAMAGE_TILT_DESCRIPTION, ModCategory.PLAYER, "true", false) {
	init {
		instance = this
	}

	companion object {
		private var instance: DamageTiltMod? = null

		fun getInstance(): DamageTiltMod? {
			return instance
		}
	}
}
