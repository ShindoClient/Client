package com.shindoclient.management.color

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.utils.ColorUtils
import java.awt.Color

class AccentColor {
    private val name: String
    private val color1: Color
    private val color2: Color
    constructor(name: String, color1: Color,  color2: Color) {
        this.name = name
        this.color1 = color1
        this.color2 = color2
    }

    val animation: SimpleAnimation = SimpleAnimation()

    val interpolateColor: Color
        get() = ColorUtils.interpolateColors(15, 0, color1, color2)

    fun getInterpolateColor(index: Int): Color {
        return ColorUtils.interpolateColors(15, index, color1, color2)
    }

    fun getName() = name
    fun getColor1() = color1
    fun getColor2() = color2

}
