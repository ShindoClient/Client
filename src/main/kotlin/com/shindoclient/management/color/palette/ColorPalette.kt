package com.shindoclient.management.color.palette

import com.shindoclient.Shindo
import com.shindoclient.animation.ColorAnimation
import com.shindoclient.management.color.Theme
import java.awt.Color

class ColorPalette {
    private val backgroundColorAnimations = arrayOfNulls<ColorAnimation>(3)
    private val fontColorAnimations = arrayOfNulls<ColorAnimation>(3)

    init {
        for (i in backgroundColorAnimations.indices) {
            backgroundColorAnimations[i] = ColorAnimation()
        }

        for (i in fontColorAnimations.indices) {
            fontColorAnimations[i] = ColorAnimation()
        }
    }

    fun getBackgroundColor(type: ColorType, alpha: Int): Color? {
        return backgroundColorAnimations[type.getIndex()]!!.getColor(getRawBackgroundColor(type, alpha))
    }

    fun getBackgroundColor(type: ColorType): Color? {
        return getBackgroundColor(type, 255)
    }

    private fun getRawBackgroundColor(type: ColorType, alpha: Int): Color {
        val theme = this.theme

        when (type) {
            ColorType.DARK -> return theme.getDarkBackgroundColor(alpha)
            ColorType.NORMAL -> return theme.getNormalBackgroundColor(alpha)
            else -> return Color(255, 0, 0, alpha)
        }
    }

    fun getFontColor(type: ColorType, alpha: Int): Color? {
        return fontColorAnimations[type.getIndex()]!!.getColor(getRawFontColor(type, alpha))
    }

    fun getFontColor(type: ColorType): Color? {
        return getFontColor(type, 255)
    }

    private fun getRawFontColor(type: ColorType, alpha: Int): Color {
        val theme = this.theme

        when (type) {
            ColorType.DARK -> return theme.getDarkFontColor(alpha)
            ColorType.NORMAL -> return theme.getNormalFontColor(alpha)
            else -> return Color(255, 0, 0, alpha)
        }
    }

    private val theme: Theme
        get() {
            val instance: Shindo? = Shindo.Companion.getInstance()

            if (instance == null || instance.getColorManager() == null) {
                return Theme.LIGHT
            }

            return instance.getColorManager().getTheme()
        }

    fun getMaterialRed(alpha: Int): Color {
        return Color(232, 38, 52, alpha)
    }

    fun getMaterialYellow(alpha: Int): Color {
        return Color(255, 255, 0, alpha)
    }

    val materialRed: Color
        get() = getMaterialRed(255)

    val materialYellow: Color
        get() = getMaterialYellow(255)
}
