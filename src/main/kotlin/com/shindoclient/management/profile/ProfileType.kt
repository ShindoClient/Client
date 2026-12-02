package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation


enum class ProfileType {
    ALL(0, TranslateText.ALL), FAVORITE(1, TranslateText.FAVORITE);

    private var id: Int
    private var nameTranslate: TranslateText
    private var textColorAnimation: ColorAnimation
    private var backgroundAnimation: SimpleAnimation

    constructor(id: Int, nameTranslate: TranslateText) {
        this.id = id
        this.nameTranslate = nameTranslate
        this.backgroundAnimation = SimpleAnimation()
        this.textColorAnimation = ColorAnimation()
    }

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getKey(): String {
        return nameTranslate.getKey()
    }

    fun getBackgroundAnimation(): SimpleAnimation {
        return backgroundAnimation
    }

    fun getTextColorAnimation(): ColorAnimation {
        return textColorAnimation
    }

    fun getId(): Int {
        return id
    }

    companion object {
        fun getTypeById(id: Int): ProfileType {
            for (type in entries) {
                if (type.getId() == id) {
                    return type
                }
            }

            return ALL
        }
    }

}
