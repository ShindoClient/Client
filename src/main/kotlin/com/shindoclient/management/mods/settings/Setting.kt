package com.shindoclient.management.mods.settings

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod

open class Setting(private val nameTranslate: TranslateText, val parent: Mod?) {
    open fun reset() {}

    val name: String?
        get() = nameTranslate.getText()

    val nameKey: String?
        get() = nameTranslate.getKey()
}
