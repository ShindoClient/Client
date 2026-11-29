package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class SlowSwingMod : Mod(Icons.ANIMAL_TURTLE_24, TranslateText.SLOW_SWING, TranslateText.SLOW_SWING_DESCRIPTION, ModCategory.PLAYER, "", false) {
    @JvmField val delaySetting: NumberSetting = NumberSetting(TranslateText.DELAY, this, 14.0, 2.0, 20.0, true)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: SlowSwingMod?
    }
}
