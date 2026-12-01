package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import java.io.File


class ImageSetting : Setting {

    private var image: File? = null

    constructor(nameTranslate: TranslateText, parent: Mod) : super(nameTranslate, parent) {
        this.image = null
        Shindo.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.image = null
    }

    fun getImage(): File? {
        return image
    }

    fun setImage(image: File?) {
        this.image = image
    }
}
