package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventWaterOverlay
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class ClearWaterMod: Mod(Lucide.DROP_24, TranslateText.CLEAR_WATER, TranslateText.CLEAR_WATER_DESCRIPTION, ModCategory.RENDER, "", false) {
	@EventTarget
	fun onWaterOverlay(event: EventWaterOverlay) {
		event.isCancelled = true
	}
}
