package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class HitDelayFixMod: Mod(Lucide.MouseRight, TranslateText.HIT_DELAY_FIX, TranslateText.HIT_DELAY_FIX_DESCRIPTION, ModCategory.PLAYER, "nodelay", true) {
	init {
		instance = this
	}

	companion object {
		private lateinit var instance: HitDelayFixMod

		@JvmStatic
		fun getInstance(): HitDelayFixMod {
			return instance
		}
	}
}
