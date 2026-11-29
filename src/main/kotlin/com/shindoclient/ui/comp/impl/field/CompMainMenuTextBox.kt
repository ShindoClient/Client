package com.shindoclient.ui.comp.impl.field

import com.shindoclient.utils.TimerUtils
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.ColorUtils
import java.awt.Color
import java.lang.StringBuilder

class CompMainMenuTextBox : CompTextBoxBase {
    private var backgroundColor: Color
    private var fontColor: Color
    private val timer = TimerUtils()

    private val animation = SimpleAnimation()

    private var title: String? = null
    private var icon: String? = null

    constructor(x: Float, y: Float, width: Float, height: Float) : super(x, y, width, height) {
        this.backgroundColor = Color.WHITE
        this.fontColor = Color.WHITE
    }

    constructor() : super(0f, 0f, 0f, 0f) {
        this.backgroundColor = Color.WHITE
        this.fontColor = Color.WHITE
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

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

        animation.setAnimation(if (!focused && this.getText().isEmpty()) 1.0f else 0.0f, 16.0)

        if (icon != null && title != null) {
            nvg.drawText(icon, this.getX() + 5, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2), fontColor, halfHeight, Fonts.LEGACYICON)

            if (this.getText().isEmpty()) {
                nvg.save()
                nvg.translate((animation.getValue() * 8) - 8, 0f)
                nvg.drawText(title, this.getX() + 16, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2) + 1, ColorUtils.applyAlpha(fontColor, (animation.getValue() * 255).toInt()), halfHeight, Fonts.REGULAR)
                nvg.restore()
            }
        }

        nvg.drawRoundedRect(this.getX(), this.getY(), this.getWidth(), this.getHeight(), 4f, backgroundColor)

        nvg.save()
        nvg.scissor(this.getX() + 1, this.getY(), this.getWidth() - 2, this.getHeight())

        addX = addX + (if (title != null && icon != null) 16 else 5)

        if (cursorPosition != selectionEnd) {
            val start = if (selectionEnd > cursorPosition) cursorPosition else selectionEnd
            val end = if (selectionEnd > cursorPosition) selectionEnd else cursorPosition

            val selectionWidth = nvg.getTextWidth(this.getText().substring(start, end), halfHeight, Fonts.REGULAR)
            val offset = nvg.getTextWidth(this.getText().substring(0, start), halfHeight, Fonts.REGULAR)

            if (selectionWidth != 0f) {
                nvg.drawRect(this.getX() + offset + addX - 1, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2), selectionWidth, nvg.getTextHeight(text, halfHeight, Fonts.REGULAR), Color(0, 135, 247))
            }
        }

        nvg.drawText(this.getText(), this.getX() + addX, this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2) + 1, fontColor, halfHeight, Fonts.REGULAR)

        if (timer.delay(600)) {
            val position = nvg.getTextWidth(this.getText(), halfHeight, Fonts.REGULAR) - nvg.getTextWidth(this.getText()
                .substring(cursorPosition), halfHeight, Fonts.REGULAR)

            if (focused && cursorPosition == selectionEnd) {
                nvg.drawRect(this.getX() + addX + position,
                    this.getY() + (this.getHeight() / 2) - (nvg.getTextHeight(text, halfHeight, Fonts.REGULAR) / 2),
                    0.7f, 10f, fontColor)
            }

            if (timer.delay(1200)) {
                timer.reset()
            }
        }

        nvg.restore()
    }

    public override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        super.mouseClicked(mouseX, mouseY, mouseButton)
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        super.keyTyped(typedChar, keyCode)
    }

    fun setEmptyText(icon: String?, title: String?) {
        this.icon = icon
        this.title = title
    }

    fun getBackgroundColor(): Color? {
        return backgroundColor
    }

    fun setBackgroundColor(backgroundColor: Color) {
        this.backgroundColor = backgroundColor
    }

    fun getFontColor(): Color? {
        return fontColor
    }

    fun setFontColor(fontColor: Color) {
        this.fontColor = fontColor
    }
}
