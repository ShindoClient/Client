package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class NametagMod : Mod(Icons.TAG_QUESTION_MARK_24, TranslateText.NAMETAG, TranslateText.NAMETAG_DESCRIPTION, ModCategory.PLAYER, "", false) {
    init {
        instance = this
    }

    companion object {
        @JvmField val instance: NametagMod?
    }
}
