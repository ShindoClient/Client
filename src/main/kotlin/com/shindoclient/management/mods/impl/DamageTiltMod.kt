package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class DamageTiltMod : Mod(Icons.VIDEO_PERSON_24, TranslateText.DAMAGE_TILT, TranslateText.DAMAGE_TILT_DESCRIPTION, ModCategory.PLAYER, "true", false) {
    init {
        instance = this
    }

    companion object {
        @JvmField val instance: DamageTiltMod?
    }
}
