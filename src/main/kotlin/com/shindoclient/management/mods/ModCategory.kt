package com.shindoclient.management.mods

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation


enum class ModCategory {
    ALL(TranslateText.ALL),
    PLAYER(TranslateText.PLAYER),
    RENDER(TranslateText.RENDER),
    HUD(TranslateText.HUD),
    WORLD(TranslateText.WORLD),
    OTHER(TranslateText.OTHER);

    private val nameTranslate: TranslateText
    private val textColorAnimation: ColorAnimation
    private val backgroundAnimation: SimpleAnimation

    constructor(nameTranslate: TranslateText) {
        this.nameTranslate = nameTranslate
        this.backgroundAnimation = SimpleAnimation()
        this.textColorAnimation = ColorAnimation()
    }

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getBackgroundAnimation(): SimpleAnimation {
        return backgroundAnimation
    }

    fun getTextColorAnimation(): ColorAnimation {
        return textColorAnimation
    }
}
