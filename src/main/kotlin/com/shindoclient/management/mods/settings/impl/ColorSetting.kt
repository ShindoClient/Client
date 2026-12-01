package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import java.awt.Color

class ColorSetting(text: TranslateText?, parent: Mod?, private var color: Color, showAlpha: Boolean) : Setting(text, parent) {
    private var hue: Float
    private var saturation: Float
    private var brightness: Float
    private var alpha: Int
    private val defaultColor: Color
    private val isShowAlpha: Boolean

    init {
        this.defaultColor = color
        this.hue = ColorUtils.getHue(color)
        this.saturation = ColorUtils.getSaturation(color)
        this.brightness = ColorUtils.getBrightness(color)
        this.alpha = color.alpha
        this.isShowAlpha = showAlpha

        Shindo.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.color = defaultColor
        this.hue = ColorUtils.getHue(color)
        this.saturation = ColorUtils.getSaturation(color)
        this.brightness = ColorUtils.getBrightness(color)
        this.alpha = color.alpha
    }

    fun getColor(): Color {
        return color
    }

    fun setColor(color: Color) {
        this.color = color
    }

    fun getDefaultColor(): Color {
        return defaultColor
    }

    fun getHue(): Float {
        return hue
    }

    fun setHue(hue: Float) {
        this.hue = hue
        this.color = ColorUtils.applyAlpha(Color.getHSBColor(hue, saturation, brightness), alpha)
    }

    fun getSaturation(): Float {
        return saturation
    }

    fun setSaturation(saturation: Float) {
        this.saturation = saturation
        this.color = ColorUtils.applyAlpha(Color.getHSBColor(hue, saturation, brightness), alpha)
    }

    fun getBrightness(): Float {
        return brightness
    }

    fun setBrightness(brightness: Float) {
        this.brightness = brightness
        this.color = ColorUtils.applyAlpha(Color.getHSBColor(hue, saturation, brightness), alpha)
    }

    fun getAlpha(): Int {
        return alpha
    }

    fun setAlpha(alpha: Int) {
        this.alpha = alpha
        this.color = ColorUtils.applyAlpha(color, alpha)
    }

    fun isShowAlpha() = isShowAlpha
}
