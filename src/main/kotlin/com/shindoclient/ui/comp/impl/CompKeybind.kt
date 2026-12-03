package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.awt.Color


class CompKeybind : Comp {
    private val setting: KeybindSetting
    private val width: Float
    private var binding: Boolean = false

    constructor(x: Float, y: Float, width: Float, setting: KeybindSetting) : super(x, y) {
        this.setting = setting
        this.width = width
    }

    constructor(width: Float, setting: KeybindSetting) : super(0f, 0f) {
        this.width = width
        this.setting = setting
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()

        val info = if (binding) "Binding..." else Keyboard.getKeyName(setting.getKeyCode())

        nvg.drawGradientRoundedRect(this.getX(), this.getY(), width, 16f, 4f, accentColor.getColor1(), accentColor.getColor2())

        nvg.drawCenteredText(info, this.getX() + (width / 2), this.getY() + 9f, Color(255, 255, 255), 8f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mosueY: Int, mouseButton: Int) {
        if (isInside(mouseX, mosueY, this.getX().toDouble(), this.getY().toDouble(), width.toDouble(), 16.0) && mouseButton == 0) {
            binding = !binding
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (binding) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                setting.setKeyCode(Keyboard.KEY_NONE)
                binding = false
                return
            }

            setting.setKeyCode(keyCode)
            binding = false
        }
    }

    fun isBinding(): Boolean {
        return binding
    }
}
