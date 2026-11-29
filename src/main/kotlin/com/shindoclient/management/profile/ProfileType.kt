package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation

enum class ProfileType(val id: Int, private val nameTranslate: TranslateText) {
    ALL(0, TranslateText.ALL), FAVORITE(1, TranslateText.FAVORITE);

    val textColorAnimation: ColorAnimation
    val backgroundAnimation: SimpleAnimation

    init {
        this.backgroundAnimation = SimpleAnimation()
        this.textColorAnimation = ColorAnimation()
    }

    val name: String?
        get() = nameTranslate.getText()

    val key: String?
        get() = nameTranslate.getKey()

    companion object {
        fun getTypeById(id: Int): ProfileType {
            for (type in entries) {
                if (type.id == id) {
                    return type
                }
            }

            return ALL
        }
    }
}
