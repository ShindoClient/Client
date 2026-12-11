package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class MinimalViewBobbingMod: Mod(Lucide.Rotate3d, TranslateText.MINIMAL_VIEW_BOBBING, TranslateText.MINIMAL_VIEW_BOBBING_DESCRIPTION, ModCategory.RENDER, "", false) {
	init {
		instance = this
	}

	companion object {
		private lateinit var instance: MinimalViewBobbingMod

		@JvmStatic
		fun getInstance(): MinimalViewBobbingMod {
			return instance
		}
	}
}
