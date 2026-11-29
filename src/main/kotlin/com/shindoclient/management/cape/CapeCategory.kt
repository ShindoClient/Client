package com.shindoclient.management.cape

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation

enum class CapeCategory(name: String) {
    ALL(TranslateText.ALL.getText()), MINECON("Minecon"), FLAG("Flags"), SOAR("Soar"), CARTOON("Cartoon"), MISC("Misc"), CUSTOM("Custom");

    val name: String?
    val backgroundAnimation: SimpleAnimation = SimpleAnimation()
    val textColorAnimation: ColorAnimation = ColorAnimation()

    init {
        this.name = name
    }
}
