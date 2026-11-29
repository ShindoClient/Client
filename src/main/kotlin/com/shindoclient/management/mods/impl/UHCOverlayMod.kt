package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class UHCOverlayMod : Mod(Icons.FOOD_APPLE_24, TranslateText.UHC_OVERLAY, TranslateText.UHC_OVERLAY_DESCRIPTION, ModCategory.RENDER, "", false) {
    val goldIngotScaleSetting: NumberSetting = NumberSetting(TranslateText.GOLD_INGOT_SCALE, this, 1.5, 1.0, 5.0, false)
    val goldNuggetScaleSetting: NumberSetting = NumberSetting(TranslateText.GOLD_NUGGET_SCALE, this, 1.5, 1.0, 5.0, false)
    val goldOreScaleSetting: NumberSetting = NumberSetting(TranslateText.GOLD_ORE_SCALE, this, 1.5, 1.0, 5.0, false)
    val goldAppleScaleSetting: NumberSetting = NumberSetting(TranslateText.GOLD_APPLE_SCALE, this, 1.5, 1.0, 5.0, false)
    val skullScaleSetting: NumberSetting = NumberSetting(TranslateText.SKULL_SCALE, this, 1.5, 1.0, 5.0, false)

    init {
        instance = this
    }

    companion object {
        val instance: UHCOverlayMod?
    }
}
