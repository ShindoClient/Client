package com.shindoclient.ui.comp.impl.field

import com.shindoclient.utils.TimerUtils
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.color.palette.ColorType
import java.awt.Color
import java.lang.StringBuilder

class CompModTextBox : CompTextBoxBase {
    private val setting: TextSetting
    private val timer = TimerUtils()

    constructor(x: Float, y: Float, width: Float, height: Float, setting: TextSetting) : super(x, y, width, height) {
        this.setting = setting
        this.setText(setting.getText())
    }

    constructor(setting: TextSetting) : super(0f, 0f, 0f, 0f) {
        this.setting = setting
        this.setText(setting.getText())
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()

        val height = this.getHeight()
        val selectionEnd = this.getSelectionEnd()
        val cursorPosition = this.getCursorPosition()
        val text = this.getText()
        val focused = this.isFocused()

        var addX = 0f
        val halfHeight = height / 2f

        var outTextSize = 0
        var resultText = ""

        for (c in this.getText().toCharArray()) {
            resultText = resultText + c.toString()

            if (nvg.getTextWidth(resultText, halfHeight, Fonts.REGULAR) + halfHeight + 5 > this.getWidth()) {
                outTextSize++

                addX = this.getWidth() - nvg.getTextWidth(resultText, halfHeight, Fonts.REGULAR) - halfHeight - 5
            }
        }

        if (selectionEnd < outTextSize) {
            val reversedText = StringBuilder(this.getText()).reverse()

            addX = this.getWidth() - nvg.getTextWidth(reversedText.toString().substring(outTextSize - selectionEnd), halfHeight, Fonts.REGULAR) - halfHeight - 5
        }

        nvg.drawRoundedRect(this.getX(), this.getY(), this.getWidth(), this.getHeight(), 4f, palette.getBackgroundColor(ColorType.NORMAL))

        nvg.save()
        nvg.scissor(this.getX() + 1, this.getY(), this.getWidth() - 2, this.getHeight())

        if (cursorPosition != selectionEnd) {
            val start = if (selectionEnd > cursorPosition) cursorPosition else selectionEnd
            val end = if (selectionEnd > cursorPosition) selectionEnd else cursorPosition

            val selectionWidth = nvg.getTextWidth(this.getText().substring(start, end), halfHeight, Fonts.REGULAR)
            val offset = nvg.getTextWidth(this.getText().substring(0, start), halfHeight, Fonts.REGULAR)

            if (selectionWidth != 0f) {
                nvg.drawRect(this.getX() + 4 + offset + addX, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2), selectionWidth, nvg.getTextHeight(text, halfHeight, Fonts.REGULAR), Color(0, 135, 247))
            }
        }

        nvg.drawText(this.getText(), this.getX() + 5 + addX, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2) + 1, palette.getFontColor(ColorType.DARK), halfHeight, Fonts.REGULAR)

        if (timer.delay(600)) {
            val position = nvg.getTextWidth(this.getText(), halfHeight, Fonts.REGULAR) - nvg.getTextWidth(this.getText()
                .substring(cursorPosition), halfHeight, Fonts.REGULAR)

            if (focused && cursorPosition == selectionEnd) {
                nvg.drawRect(this.getX() + 5 + addX + position,
                    this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2),
                    0.7f, 10f, palette.getFontColor(ColorType.DARK))
            }

            if (timer.delay(1200)) {
                timer.reset()
            }
        }

        if (!focused) {
            setting.setText(this.getText())
        }

        nvg.restore()
    }

    public override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        super.mouseClicked(mouseX, mouseY, mouseButton)
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        super.keyTyped(typedChar, keyCode)
    }
}
