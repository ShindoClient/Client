package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import org.lwjgl.input.Keyboard
import java.awt.Color

class CompKeybind : Comp {
    private val setting: KeybindSetting
    private val width: Float
    var isBinding: Boolean = false
        private set

    constructor(x: Float, y: Float, width: Float, setting: KeybindSetting) : super(x, y) {
        this.setting = setting
        this.width = width
    }

    constructor(width: Float, setting: KeybindSetting) : super(0f, 0f) {
        this.width = width
        this.setting = setting
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()

        val info = if (this.isBinding) "Binding..." else Keyboard.getKeyName(setting.getKeyCode())

        nvg.drawGradientRoundedRect(this.getX(), this.getY(), width, 16f, 4f, accentColor.getColor1(), accentColor.getColor2())

        nvg.drawCenteredText(info, this.getX() + (width / 2), this.getY() + 9f, Color(255, 255, 255), 8f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mosueY: Int, mouseButton: Int) {
        if (MouseUtils.isInside(mouseX, mosueY, this.getX().toDouble(), this.getY().toDouble(), width.toDouble(), 16.0) && mouseButton == 0) {
            this.isBinding = !this.isBinding
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (this.isBinding) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                setting.setKeyCode(Keyboard.KEY_NONE)
                this.isBinding = false
                return
            }

            setting.setKeyCode(keyCode)
            this.isBinding = false
        }
    }
}
