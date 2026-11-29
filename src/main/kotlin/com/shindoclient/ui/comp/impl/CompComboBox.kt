package com.shindoclient.ui.comp.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.utils.MathUtils
import java.awt.Color

class CompComboBox : Comp {
    private val changeAnimation = SimpleAnimation()
    private val setting: ComboSetting
    private val width: Float
    private var changeDirection: Int

    constructor(x: Float, y: Float, width: Float, setting: ComboSetting) : super(x, y) {
        this.width = width
        this.setting = setting
        this.changeDirection = 1
        this.changeAnimation.setValue(1f)
    }

    constructor(width: Float, setting: ComboSetting) : super(0f, 0f) {
        this.width = width
        this.setting = setting
        this.changeDirection = 1
        this.changeAnimation.setValue(1f)
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()

        changeAnimation.setAnimation(changeDirection.toFloat(), 16.0)

        nvg.drawGradientRoundedRect(this.getX(), this.getY(), width, 16f, 4f, accentColor.getColor1(), accentColor.getColor2())

        nvg.drawCenteredText(setting.getOption()
            .getName(), this.getX() + (width / 2) + ((changeDirection - changeAnimation.getValue()) * 22), this.getY() + 9f, Color(255, 255, 255, (MathUtils.abs((changeAnimation.getValue() * 255).toDouble())).toInt()), 8f, Fonts.REGULAR)

        nvg.drawText("<", this.getX() + 4, this.getY() + 4f, Color.WHITE, 10f, Fonts.REGULAR)
        nvg.drawText(">", this.getX() + width - 10, this.getY() + 4f, Color.WHITE, 10f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val max = setting.getOptions().size
        var modeIndex = setting.getOptions().indexOf(setting.getOption())

        if (mouseButton == 0) {
            if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), 16.0, 16.0)) {
                changeAnimation.setValue(0f)

                if (modeIndex > 0) {
                    modeIndex--
                } else {
                    modeIndex = max - 1
                }

                changeDirection = 1
                setting.setOption(setting.getOptions().get(modeIndex))
            }

            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + width - 16).toDouble(), this.getY().toDouble(), 16.0, 16.0)) {
                changeAnimation.setValue(0f)

                if (modeIndex < max - 1) {
                    modeIndex++
                } else {
                    modeIndex = 0
                }

                changeDirection = -1
                setting.setOption(setting.getOptions().get(modeIndex))
            }
        }
    }

    fun getSetting(): ComboSetting? {
        return setting
    }
}
