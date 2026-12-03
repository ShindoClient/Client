package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.MathUtils.roundToPlace
import com.shindoclient.utils.mouse.MouseUtils.isInside
import net.minecraft.util.ResourceLocation
import java.awt.Color
import kotlin.math.max
import kotlin.math.min


class CompColorPicker : Comp {
    private val openAnimation = SimpleAnimation()
    private val hueAnimation = SimpleAnimation()
    private val saturationAnimation = SimpleAnimation()
    private val brightnessAnimation = SimpleAnimation()
    private val alphaAnimation = SimpleAnimation()

    private val colorSetting: ColorSetting
    private var open: Boolean
    private var scale: Float
    private var saturationValueSize: Float = 0f
    private var brightnessValueSize: Float = 0f
    private var alphaValueSize: Float = 0f
    private var hueValueHeight: Float = 0f
    private var hueDragging = false
    private var sbDragging: Boolean = false
    private var alphaDragging: Boolean = false

    constructor(x: Float, y: Float, setting: ColorSetting) : super(x, y) {
        this.colorSetting = setting
        this.scale = 1.0f
        this.open = false
    }

    constructor(setting: ColorSetting) : super(0f, 0f) {
        this.colorSetting = setting
        this.scale = 1.0f
        this.open = false
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val nvg = getInstance().getNanoVGManager()

        openAnimation.setAnimation(if (open) 1.1f else 0.0f, 16.0)

        nvg.save()
        nvg.translate(0f, 26 * scale)

        val hueMaxValue = 1.0f
        val hueMinValue = 0.0f
        val hueValue = colorSetting.getHue()
        val size = 100 * scale

        nvg.scale(this.getX(), this.getY(), size, 0f, max(0f, openAnimation.value - 0.1f))

        hueValueHeight = (size - (12 * scale)) * (hueValue - hueMinValue) / (hueMaxValue - hueMinValue)

        val hueDiff = min(size, max(0f, mouseY - (this.getY() + (28 * scale)))).toDouble()

        hueAnimation.setAnimation(hueValueHeight, 16.0)

        if (hueDragging) {
            if (hueDiff == 0.0) {
                colorSetting.setHue(hueMinValue)
            } else {
                colorSetting.setHue(roundToPlace(((hueDiff / size) * (hueMaxValue - hueMinValue) + hueMinValue), 2).toFloat())
            }
        }

        val sbMaxValue = 1.0f
        val sbMinValue = 0.0f
        val saturationValue = colorSetting.getSaturation()
        val brightnessValue = colorSetting.getBrightness()

        saturationValueSize = (size - (12 * scale)) * (saturationValue - sbMinValue) / (sbMaxValue - sbMinValue)
        brightnessValueSize = (size - (12 * scale)) * (brightnessValue - sbMinValue) / (sbMaxValue - sbMinValue)

        val brightnessDiff = min(size, max(0f, (this.getY() + (30 * scale)) + size - mouseY)).toDouble()
        val saturationDiff = min(size, max(0f, mouseX - (this.getX() - (4 * scale)))).toDouble()

        brightnessAnimation.setAnimation(brightnessValueSize, 20.0)
        saturationAnimation.setAnimation(saturationValueSize, 20.0)

        if (sbDragging) {
            if (brightnessDiff == 0.0) {
                colorSetting.setBrightness(sbMinValue)
            } else {
                colorSetting.setBrightness(roundToPlace(((brightnessDiff / size) * (sbMaxValue - sbMinValue) + sbMinValue), 2).toFloat())
            }

            if (saturationDiff == 0.0) {
                colorSetting.setSaturation(sbMinValue)
            } else {
                colorSetting.setSaturation(roundToPlace(((saturationDiff / size) * (sbMaxValue - sbMinValue) + sbMinValue), 2).toFloat())
            }
        }

        val alphaMaxValue = 255f
        val alphaMinValue = 0f
        val alphaValue = colorSetting.getAlpha().toFloat()
        val alphaWidth = size + (18 * scale)

        val alphaDiff = min(alphaWidth, max(0f, mouseX - (this.getX() - (4 * scale)))).toDouble()

        alphaValueSize = (alphaWidth - (12 * scale)) * (alphaValue - alphaMinValue) / (alphaMaxValue - alphaMinValue)

        alphaAnimation.setAnimation(alphaValueSize, 20.0)

        if (alphaDragging) {
            if (colorSetting.isShowAlpha()) {
                if (alphaDiff == 0.0) {
                    colorSetting.setAlpha(0)
                } else {
                    colorSetting.setAlpha(roundToPlace(((alphaDiff / alphaWidth) * (alphaMaxValue - alphaMinValue) + alphaMinValue), 2).toInt())
                }
            } else {
                colorSetting.setAlpha(255)
            }
        }

        nvg.drawHSBBox(this.getX(), this.getY(), size, size, 6f * scale, Color.getHSBColor(colorSetting.getHue(), 1f, 1f))
        nvg.drawRoundedImage(ResourceLocation("shindo/hue.png"), this.getX() + (106 * scale), this.getY(), 12 * scale, size, 3 * scale)
        nvg.drawArc(this.getX() + (112 * scale), this.getY() + hueAnimation.value + (6 * scale), 3 * scale, 0f, 360f, 1.2f * scale, Color.WHITE)
        nvg.drawArc(this.getX() + saturationAnimation.value + (6 * scale), this.getY() + size - brightnessAnimation.value - (6 * scale), 3 * scale, 0f, 360f, 1.2f * scale, Color.WHITE)

        if (colorSetting.isShowAlpha()) {
            nvg.drawRoundedImage(ResourceLocation("shindo/alpha.png"), this.getX(), this.getY() + (106 * scale), size + (18 * scale), 12 * scale, 3 * scale)
            nvg.drawAlphaBar(this.getX(), this.getY() + (106 * scale), alphaWidth, 12 * scale, 3 * scale, Color.getHSBColor(colorSetting.getHue(), 1f, 1f))
            nvg.drawArc(this.getX() + alphaAnimation.value + (6 * scale), this.getY() + (112 * scale), 3 * scale, 0f, 360f, 1.2f * scale, Color.WHITE)
        }

        nvg.restore()

        nvg.drawRoundedRect(this.getX() + (106 * scale), this.getY(), 16 * scale, 16 * scale, 4f, colorSetting.getColor())
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (open) {
            val size = 100 * scale
            val alphaWidth = size + (18 * scale)
            val addY = 26 * scale

            if (mouseButton == 0) {
                if (isInside(mouseX, mouseY, (this.getX() + (106 * scale)).toDouble(), (this.getY() + addY).toDouble(), (12 * scale).toDouble(), size.toDouble())) {
                    hueDragging = true
                }

                if (isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() + addY).toDouble(), size.toDouble(), size.toDouble())) {
                    sbDragging = true
                }

                if (isInside(mouseX, mouseY, this.getX()
                        .toDouble(), (this.getY() + (106 * scale) + addY).toDouble(), alphaWidth.toDouble(), (12 * scale).toDouble()) && colorSetting.isShowAlpha()
                ) {
                    alphaDragging = true
                }
            }
        }

        if (mouseButton == 0) {
            if (isInsideOpen(mouseX, mouseY)) {
                open = !open
            }
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        hueDragging = false
        sbDragging = false
        alphaDragging = false
    }

    fun getScale(): Float {
        return scale
    }

    fun setScale(scale: Float) {
        this.scale = scale
    }

    fun isOpen(): Boolean {
        return open
    }

    fun setOpen(open: Boolean) {
        this.open = open
    }

    fun isShowAlpha(): Boolean {
        return colorSetting.isShowAlpha()
    }

    fun isInsideOpen(mouseX: Int, mouseY: Int): Boolean {
        return isInside(mouseX, mouseY, (this.getX() + (106 * scale)).toDouble(), this.getY().toDouble(), (16 * scale).toDouble(), (16 * scale).toDouble())
    }
}
