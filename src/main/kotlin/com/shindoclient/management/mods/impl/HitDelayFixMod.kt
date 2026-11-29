package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class HitDelayFixMod : Mod(Icons.WINDOW_DEV_TOOLS_24, TranslateText.HIT_DELAY_FIX, TranslateText.HIT_DELAY_FIX_DESCRIPTION, ModCategory.PLAYER, "nodelay", true) {
    init {
        instance = this
    }

    companion object {
        @JvmField val instance: HitDelayFixMod?
    }
}
