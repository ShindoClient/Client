package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.MathUtils.roundToPlace
import com.shindoclient.utils.mouse.MouseUtils.isInside
import kotlin.math.max
import kotlin.math.min


class CompSlider : Comp {
    private val setting: NumberSetting
    private var width: Double
    private var height: Double

    private var baseWidth: Double = 0.0
    private var valueWidth: Double = 0.0
    private var dragging: Boolean = false
    private var circle: Boolean
    private var showValue: Boolean

    private val animation = SimpleAnimation()
    private val draggingAnimation = SimpleAnimation()

    constructor(x: Float, y: Float, setting: NumberSetting, width: Float) : super(x, y) {
        this.setting = setting
        this.width = width.toDouble()
        this.height = 4.0
        this.circle = true
        this.showValue = true
    }

    constructor(setting: NumberSetting) : super(0f, 0f) {
        this.setting = setting
        this.width = 90.0
        this.height = 4.0
        this.circle = true
        this.showValue = true
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()
        val palette = colorManager.getPalette()

        val maxValue = setting.getMaxValue()
        val minValue = setting.getMinValue()
        val value = setting.getValue()

        baseWidth = width * (maxValue - minValue) / (maxValue - minValue)
        valueWidth = width * (value - minValue) / (maxValue - minValue)

        val diff = min(width, max(0f, mouseX - (this.getX() - 1.5f)).toDouble())

        if (dragging) {
            if (diff == 0.0) {
                setting.setValue(minValue)
            } else {
                setting.setValue(roundToPlace(((diff / width) * (maxValue - minValue) + minValue), 2))
            }
        }

        animation.setAnimation(valueWidth.toFloat(), 16.0)
        draggingAnimation.setAnimation(if (isInside(mouseX, mouseY, (this.getX() - 6).toDouble(), (this.getY() - 3).toDouble(), baseWidth + 12, height * height)) 1.0f else 0.0f, 16.0)

        nvg.drawRoundedRect(this.getX(), this.getY(), baseWidth.toFloat(), height.toFloat(), 2f, palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawGradientRoundedRect(this.getX(), this.getY(), animation.value, height.toFloat(), 2f, accentColor.getColor1(), accentColor.getColor2())

        if (circle) {
            nvg.drawGradientRoundedRect(this.getX() + animation.value - 6, this.getY() - 2, 8f, 8f, 4f, accentColor.getColor1(), accentColor.getColor2())
        }

        if (showValue) {
            nvg.save()
            nvg.translate(0f, 2 - (draggingAnimation.value * 2))

            nvg.drawText(value.toString(), this.getX() + animation.value - (nvg.getTextWidth(value.toString(), 7f, Fonts.REGULAR) / 2),
                this.getY() - 10, palette.getFontColor(ColorType.NORMAL, (draggingAnimation.value * 255).toInt()), 7f, Fonts.REGULAR)

            nvg.restore()
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (isInside(mouseX, mouseY, (this.getX() - 6).toDouble(), (this.getY() - 3).toDouble(), baseWidth + 12, height * height) && mouseButton == 0) {
            dragging = true
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        dragging = false
    }

    fun getWidth(): Double {
        return width
    }

    fun setWidth(width: Double) {
        this.width = width
    }

    fun getHeight(): Double {
        return height
    }

    fun setHeight(height: Double) {
        this.height = height
    }

    fun getSetting(): NumberSetting {
        return setting
    }

    fun setCircle(circle: Boolean) {
        this.circle = circle
    }

    fun setShowValue(showValue: Boolean) {
        this.showValue = showValue
    }
}
