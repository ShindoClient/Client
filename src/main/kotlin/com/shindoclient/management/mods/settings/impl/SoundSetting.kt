package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import java.io.File

class SoundSetting(nameTranslate: TranslateText?, parent: Mod?) : Setting(nameTranslate, parent) {
    var sound: File? = null

    init {
        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.sound = null
    }
}
