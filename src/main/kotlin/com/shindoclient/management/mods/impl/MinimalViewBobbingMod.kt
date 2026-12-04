package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class MinimalViewBobbingMod: Mod(Lucide.DATA_SUNBURST_24, TranslateText.MINIMAL_VIEW_BOBBING, TranslateText.MINIMAL_VIEW_BOBBING_DESCRIPTION, ModCategory.RENDER, "", false) {
	init {
		instance = this
	}

	companion object {
		@JvmField val instance: MinimalViewBobbingMod?
	}
}
