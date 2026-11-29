package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventGamma
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod

class FullbrightMod : Mod(Icons.FLASHLIGHT_24, TranslateText.FULLBRIGHT, TranslateText.FULLBRIGHT_DESCRIPTION, ModCategory.PLAYER, "nightvision", false) {
    @EventTarget fun onGamma(event: EventGamma) {
        event.setGamma(20f)
    }

    override fun onEnable() {
        super.onEnable()
        mc.renderGlobal.loadRenderers()
    }

    override fun onDisable() {
        super.onDisable()
        mc.renderGlobal.loadRenderers()
    }
}
