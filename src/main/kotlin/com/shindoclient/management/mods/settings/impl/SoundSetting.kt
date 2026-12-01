package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import java.io.File


class SoundSetting : Setting {
    private var sound: File? = null

    constructor(nameTranslate: TranslateText, parent: Mod) : super(nameTranslate, parent) {


        this.sound = null

        Shindo.getInstance().getModManager().addSettings(this)
    }

    public override fun reset() {
        this.sound = null
    }

    fun getSound(): File? {
        return sound
    }

    fun setSound(sound: File?) {
        this.sound = sound
    }
}
