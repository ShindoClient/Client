package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class FemaleGenderMod : Mod(Icons.BALLOON_24, TranslateText.FEMALE_GENDER, TranslateText.FEMALE_GENDER_DESCRIPTION, ModCategory.PLAYER, "boobs", false) {
    init {
        instance = this
    }

    companion object {
        @JvmField val instance: FemaleGenderMod?
    }
}
