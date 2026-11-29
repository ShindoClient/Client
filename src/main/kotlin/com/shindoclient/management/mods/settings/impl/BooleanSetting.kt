package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting

class BooleanSetting(text: TranslateText?, parent: Mod?, var isToggled: Boolean) : Setting(text, parent) {
    val isDefaultValue: Boolean

    init {
        this.isDefaultValue = isToggled

        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.isToggled = this.isDefaultValue
    }
}
