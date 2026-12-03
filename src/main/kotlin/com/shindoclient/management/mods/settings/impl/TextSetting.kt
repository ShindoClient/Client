package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting


class TextSetting : Setting {
    private var defaultText: String
    private var text: String

    constructor(tText: TranslateText, parent: Mod, text: String) : super(tText, parent) {

        this.text = text
        this.defaultText = text

        Shindo.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.text = defaultText
    }

    fun getText(): String {
        return text
    }

    fun setText(text: String) {
        this.text = text
    }

    fun getDefaultText(): String {
        return defaultText
    }
}
