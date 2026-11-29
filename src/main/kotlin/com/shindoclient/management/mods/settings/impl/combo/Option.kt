package com.shindoclient.management.mods.settings.impl.combo

import com.shindoclient.management.language.TranslateText

class Option(private val nameTranslate: TranslateText) {
    val name: String?
        get() = nameTranslate.getText()

    val nameKey: String?
        get() = nameTranslate.getKey()

    val translate: TranslateText?
        get() = nameTranslate
}
