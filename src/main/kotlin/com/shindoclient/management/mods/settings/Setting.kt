package com.shindoclient.management.mods.settings

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.language.TranslateText.getKey
import com.shindoclient.management.language.TranslateText.getText
import com.shindoclient.management.mods.Mod


open class Setting {
    private var parent: Mod? = null
    private var nameTranslate: TranslateText? = null

    constructor(nameTranslate: TranslateText?, parent: Mod?) {
        this.nameTranslate = nameTranslate
        this.parent = parent
    }

    open fun reset() {}

    fun getParent(): Mod? {
        return parent
    }

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getNameKey(): String {
        return nameTranslate.getKey()
    }
}
