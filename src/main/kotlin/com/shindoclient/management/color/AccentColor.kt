package com.shindoclient.management.color

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.utils.ColorUtils.interpolateColors
import java.awt.Color


class AccentColor {

    private val animation = SimpleAnimation()

    private val name: String
    private val color1: Color
    private val color2: Color
    constructor(name: String, color1: Color,  color2: Color) {
        this.name = name
        this.color1 = color1
        this.color2 = color2
    }

    fun getName(): String {
        return name
    }

    fun getColor1(): Color {
        return color1
    }

    fun getColor2(): Color {
        return color2
    }

    fun getInterpolateColor(): Color {
        return interpolateColors(15, 0, color1, color2)
    }

    fun getInterpolateColor(index: Int): Color {
        return interpolateColors(15, index, color1, color2)
    }

    fun getAnimation(): SimpleAnimation {
        return animation
    }

}
