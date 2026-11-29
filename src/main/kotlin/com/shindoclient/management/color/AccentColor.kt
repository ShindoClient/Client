package com.shindoclient.management.color

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.utils.ColorUtils
import java.awt.Color

class AccentColor(val name: String?, val color1: Color?, val color2: Color?) {
    val animation: SimpleAnimation = SimpleAnimation()

    val interpolateColor: Color
        get() = ColorUtils.interpolateColors(15, 0, color1, color2)

    fun getInterpolateColor(index: Int): Color {
        return ColorUtils.interpolateColors(15, index, color1, color2)
    }
}
