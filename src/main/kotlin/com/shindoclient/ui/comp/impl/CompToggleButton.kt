package com.shindoclient.ui.comp.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.animation.ColorAnimation
import com.shindoclient.management.color.palette.ColorPalette
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.Color

class CompToggleButton : Comp {
    private val opacityAnimation = SimpleAnimation()
    private val toggleAnimation = SimpleAnimation()
    private val circleAnimation = ColorAnimation()

    private val setting: BooleanSetting

    var scale: Float

    constructor(x: Float, y: Float, scale: Float, setting: BooleanSetting) : super(x, y) {
        val palette: ColorPalette = Shindo.Companion.getInstance().getColorManager().getPalette()

        this.setting = setting
        this.scale = scale
        toggleAnimation.setValue(if (setting.isToggled()) 20.5f else 2.5f)
        circleAnimation.setColor(if (setting.isToggled()) Color.WHITE else palette.getBackgroundColor(ColorType.DARK))
    }

    constructor(setting: BooleanSetting) : super(0f, 0f) {
        val palette: ColorPalette = Shindo.Companion.getInstance().getColorManager().getPalette()

        this.setting = setting
        this.scale = 1.0f
        toggleAnimation.setValue(if (setting.isToggled()) 20.5f else 2.5f)
        circleAnimation.setColor(if (setting.isToggled()) Color.WHITE else palette.getBackgroundColor(ColorType.DARK))
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()
        val palette = colorManager.getPalette()

        val x = this.getX()
        val y = this.getY()
        val width = 34 * scale
        val height = 16 * scale
        val circle = 11 * scale
        val toggled = setting.isToggled()

        opacityAnimation.setAnimation(if (toggled) 1.0f else 0.0f, 14.0)
        toggleAnimation.setAnimation(if (toggled) 20.5f else 2.5f, 14.0)

        nvg.drawRoundedRect(x, y, width, height, (7 * scale), palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawGradientRoundedRect(x, y, width, height, (7.4f * scale), ColorUtils.applyAlpha(accentColor.getColor1(), (opacityAnimation.getValue() * 255).toInt()), ColorUtils.applyAlpha(accentColor.getColor2(), (opacityAnimation.getValue() * 255).toInt()))
        nvg.drawRoundedRect(x + (toggleAnimation.getValue() * scale), y + (2.5f * scale), circle, circle, circle / 2, circleAnimation.getColor(if (toggled) Color.WHITE else palette.getBackgroundColor(ColorType.DARK), 16))
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val x = this.getX()
        val y = this.getY()
        val width = 34 * scale
        val height = 16 * scale

        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble()) && mouseButton == 0) {
            setting.setToggled(!setting.isToggled())
        }
    }

    fun getSetting(): BooleanSetting? {
        return setting
    }
}
