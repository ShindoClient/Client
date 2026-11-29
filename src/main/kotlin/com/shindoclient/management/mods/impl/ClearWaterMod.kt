package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventWaterOverlay
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod

class ClearWaterMod : Mod(Icons.DROP_24, TranslateText.CLEAR_WATER, TranslateText.CLEAR_WATER_DESCRIPTION, ModCategory.RENDER, "", false) {
    @EventTarget fun onWaterOverlay(event: EventWaterOverlay) {
        event.setCancelled(true)
    }
}
