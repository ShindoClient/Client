package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class ShinyPotsMod : Mod(Icons.DRINK_BEER_24, TranslateText.SHINY_POTS, TranslateText.SHINY_POTS_DESCRIPTION, ModCategory.RENDER, "", false) {
    init {
        instance = this
    }

    companion object {
        @JvmField val instance: ShinyPotsMod?
    }
}
