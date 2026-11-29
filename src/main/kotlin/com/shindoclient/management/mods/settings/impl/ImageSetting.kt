package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import java.io.File

class ImageSetting(nameTranslate: TranslateText?, parent: Mod?) : Setting(nameTranslate, parent) {
    var image: File? = null

    init {
        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.image = null
    }
}
