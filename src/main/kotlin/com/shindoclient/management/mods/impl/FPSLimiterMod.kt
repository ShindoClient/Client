package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class FPSLimiterMod : Mod(Icons.LOCK_MULTIPLE_24, TranslateText.FPS_LIMITER, TranslateText.FPS_LIMITER_DESCRIPTION, ModCategory.OTHER, "", false) {
    @JvmField val limitMaxFpsSetting: BooleanSetting = BooleanSetting(TranslateText.LIMIT_MAX_FPS, this, true)
    @JvmField val maxFpsSetting: NumberSetting = NumberSetting(TranslateText.MAX_FPS, this, 480.0, 240.0, 1440.0, true)
    @JvmField val limitGuiFps: BooleanSetting = BooleanSetting(TranslateText.LIMIT_GUI_FPS, this, true)
    @JvmField val guiFpsSetting: NumberSetting = NumberSetting(TranslateText.GUI_FPS, this, 30.0, 1.0, 240.0, true)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: FPSLimiterMod?
    }
}
