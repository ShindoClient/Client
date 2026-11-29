package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting

class TextSetting(tText: TranslateText?, parent: Mod?, var text: String?) : Setting(tText, parent) {
    val defaultText: String?

    init {
        this.defaultText = text

        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.text = defaultText
    }
}
