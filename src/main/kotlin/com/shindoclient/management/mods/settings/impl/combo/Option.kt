package com.shindoclient.management.mods.settings.impl.combo

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.language.TranslateText.getKey
import com.shindoclient.management.language.TranslateText.text


class Option {
    private val nameTranslate: TranslateText

    constructor(nameTranslate: TranslateText) {
        this.nameTranslate = nameTranslate
    }

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getNameKey(): String {
        return nameTranslate.getKey()
    }

    fun getTranslate(): TranslateText {
        return nameTranslate
    }
}
