package com.shindoclient.utils

import net.minecraft.client.renderer.GlStateManager
import java.awt.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ColorUtils {
    fun getRainbow(index: Int, speed: Double, alpha: Int): Color {
        val angle = ((System.currentTimeMillis() / speed + index) % 360).toInt()
        val hue = angle / 360f
        val color = Color.HSBtoRGB(hue, 1f, 1f)
        val c = Color(color)
        return Color(c.red, c.green, c.blue, alpha)
    }

    fun interpolateColors(speed: Int, index: Int, start: Color, end: Color): Color {
        var angle = (((System.currentTimeMillis()) / speed + index) % 360).toInt()
        angle = (if (angle >= 180) 360 - angle else angle) * 2

        return interpolateColorHue(start, end, angle / 360f)
    }

    private fun interpolateColorHue(color1: Color, color2: Color, amount: Float): Color {
        var amount = amount
        amount = min(1f, max(0f, amount))

        val color1HSB = Color.RGBtoHSB(color1.red, color1.green, color1.blue, null)
        val color2HSB = Color.RGBtoHSB(color2.red, color2.green, color2.blue, null)

        val resultColor = Color.getHSBColor(MathUtils.interpolateFloat(color1HSB[0], color2HSB[0], amount.toDouble()), MathUtils.interpolateFloat(color1HSB[1], color2HSB[1], amount.toDouble()), MathUtils.interpolateFloat(color1HSB[2], color2HSB[2], amount.toDouble()))

        return Color(resultColor.red, resultColor.green, resultColor.blue, MathUtils.interpolateInt(color1.alpha, color2.alpha, amount.toDouble()))
    }

    fun getHue(color: Color): Float {
        return rgbToHsb(color)[0]
    }

    fun getSaturation(color: Color): Float {
        return rgbToHsb(color)[1]
    }

    fun getBrightness(color: Color): Float {
        return rgbToHsb(color)[2]
    }

    private fun rgbToHsb(color: Color): FloatArray {
        val hsv = FloatArray(3)

        Color.RGBtoHSB(color.red, color.green, color.blue, hsv)

        return hsv
    }

    fun removeColorCode(text: String): String {
        return text.replace(("\\u00a7" + "1").toRegex(), "").replace(("\\u00a7" + "2").toRegex(), "").replace(("\\u00a7" + "3").toRegex(), "")
            .replace(("\\u00a7" + "4").toRegex(), "").replace(("\\u00a7" + "5").toRegex(), "").replace(("\\u00a7" + "6").toRegex(), "")
            .replace(("\\u00a7" + "7").toRegex(), "").replace(("\\u00a7" + "8").toRegex(), "").replace(("\\u00a7" + "9").toRegex(), "")
            .replace(("\\u00a7" + "a").toRegex(), "").replace(("\\u00a7" + "b").toRegex(), "").replace(("\\u00a7" + "c").toRegex(), "")
            .replace(("\\u00a7" + "d").toRegex(), "").replace(("\\u00a7" + "e").toRegex(), "").replace(("\\u00a7" + "f").toRegex(), "")
            .replace(("\\u00a7" + "g").toRegex(), "").replace(("\\u00a7" + "k").toRegex(), "").replace(("\\u00a7" + "l").toRegex(), "")
            .replace(("\\u00a7" + "m").toRegex(), "").replace(("\\u00a7" + "n").toRegex(), "").replace(("\\u00a7" + "o").toRegex(), "")
            .replace(("\\u00a7" + "r").toRegex(), "")
    }

    @JvmStatic fun setColor(color: Int, alpha: Float) {
        val r = (color shr 16 and 255).toFloat() / 255.0f
        val g = (color shr 8 and 255).toFloat() / 255.0f
        val b = (color and 255).toFloat() / 255.0f

        GlStateManager.color(r, g, b, alpha)
    }

    fun getColorByInt(color: Int): Color {
        val r = (color shr 16 and 255).toFloat() / 255.0f
        val g = (color shr 8 and 255).toFloat() / 255.0f
        val b = (color and 255).toFloat() / 255.0f
        val a = (color shr 24 and 255).toFloat() / 255.0f

        return Color(r, g, b, a)
    }

    fun setColor(color: Int) {
        setColor(color, (color shr 24 and 255).toFloat() / 255.0f)
    }

    fun resetColor() {
        GlStateManager.color(1f, 1f, 1f, 1f)
    }

    fun applyAlpha(color: Color, alpha: Int): Color {
        val r = color.red
        val g = color.green
        val b = color.blue

        return Color(r, g, b, alpha)
    }

    fun applyAlpha(color: Int, alpha: Int): Int {
        val r = (color shr 16) and 255
        val g = (color shr 8) and 255
        val b = color and 255

        return (alpha shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun getAlphaByInt(color: Int): Float {
        val a = (color shr 24 and 255).toFloat() / 255.0f

        return a
    }

    fun applyAlpha(color: Color, alphaFactor: Float): Color {
        val alpha = max(0, min(255, (color.alpha * alphaFactor).roundToInt()))
        return Color(color.red, color.green, color.blue, alpha)
    }
}
