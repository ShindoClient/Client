package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class FPSSpooferMod : Mod(Icons.ANIMAL_RABBIT_24, TranslateText.FPS_SPOOFER, TranslateText.FPS_SPOOFER_DESCRIPTION, ModCategory.OTHER, "fake", false) {
    @JvmField val multiplierSetting: NumberSetting = NumberSetting(TranslateText.MULTIPLIER, this, 2.0, 1.0, 30.0, true)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: FPSSpooferMod?
    }
}
