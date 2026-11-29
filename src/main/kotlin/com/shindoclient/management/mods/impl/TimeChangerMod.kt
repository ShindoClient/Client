package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class TimeChangerMod : Mod(Icons.GLOBE_CLOCK_24, TranslateText.TIME_CHANGER, TranslateText.TIME_CHANGER_DESCRIPTION, ModCategory.WORLD, "weather", false) {
    @JvmField val timeSetting: NumberSetting = NumberSetting(TranslateText.TIME, this, 12.0, 0.0, 24.0, false)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: TimeChangerMod?
    }
}
