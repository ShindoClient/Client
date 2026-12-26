package com.shindoclient.gui.minecraft.comps

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.ui.comp.impl.field.CompTextBoxBase
import java.awt.Color
import kotlin.math.max
import kotlin.math.min

class McTextField(
	x: Float,
	y: Float,
	width: Float,
	height: Float,
	private val placeholder: String,
	private val onChange: (String) -> Unit,
) : CompTextBoxBase(x, y, width, height) {

	var visible = true

	fun type(typedChar: Char, keyCode: Int) {
		val before = getText()
		keyTyped(typedChar, keyCode)
		if (getText() != before) onChange(getText())
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (visible) super.mouseClicked(mouseX, mouseY, mouseButton) else setFocused(false)
	}

	override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
		if (!visible) return

		val instance = Shindo.getInstance()
		val nvg = instance.getNanoVGManager()
		val accent = instance.getColorManager().getCurrentColor()

		val x = getX()
		val y = getY()
		val width = getWidth()
		val height = getHeight()
		val text = getText()
		val cursor = getCursorPosition().coerceIn(0, text.length)
		val selection = getSelectionEnd().coerceIn(0, text.length)

		nvg.drawRoundedRect(x, y, width, height, 4.5f, Color(0, 0, 0, 120))
		if (isFocused()) {
			nvg.drawGradientOutlineRoundedRect(x, y, width, height, 4.5f, 1.2f, accent.getColor1(), accent.getColor2())
		}

		fun widthTo(index: Int) = nvg.getTextWidth(text.substring(0, index), SIZE, Fonts.REGULAR)

		val visibleWidth = width - PADDING * 2
		val shift = max(widthTo(cursor) - visibleWidth, 0f)
		val textX = x + PADDING - shift
		val textY = y + height / 2f - SIZE / 2f

		nvg.save()
		nvg.scissor(x + 2f, y, width - 4f, height)

		if (cursor != selection) {
			val start = widthTo(min(cursor, selection))
			val end = widthTo(max(cursor, selection))
			nvg.drawRect(textX + start, textY - 1f, end - start, SIZE + 2f, Color(0, 135, 247))
		}

		if (text.isEmpty() && !isFocused()) {
			nvg.drawText(placeholder, textX, textY, Color(255, 255, 255, 100), SIZE, Fonts.REGULAR)
		} else {
			nvg.drawText(text, textX, textY, Color.WHITE, SIZE, Fonts.REGULAR)
		}

		if (isFocused() && System.currentTimeMillis() / 500 % 2 == 0L) {
			nvg.drawRect(textX + widthTo(cursor), textY - 1f, 0.7f, SIZE + 2f, Color.WHITE)
		}

		nvg.restore()
	}

	private companion object {
		const val SIZE = 9f
		const val PADDING = 6f
	}
}
