package com.shindoclient.management.mods

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation

enum class ModCategory(private val nameTranslate: TranslateText) {
    ALL(TranslateText.ALL),
    PLAYER(TranslateText.PLAYER),
    RENDER(TranslateText.RENDER),
    HUD(TranslateText.HUD),
    WORLD(TranslateText.WORLD),
    OTHER(TranslateText.OTHER);

    val textColorAnimation: ColorAnimation
    val backgroundAnimation: SimpleAnimation

    init {
        this.backgroundAnimation = SimpleAnimation()
        this.textColorAnimation = ColorAnimation()
    }

    val name: String?
        get() = nameTranslate.getText()
}
