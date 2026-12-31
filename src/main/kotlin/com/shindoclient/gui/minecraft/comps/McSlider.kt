package com.shindoclient.gui.minecraft.comps

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import eu.shoroa.contrib.render.Blur
import org.lwjgl.input.Mouse
import java.awt.Color
import kotlin.math.roundToInt

class McSlider(
	private val x: Float,
	private val y: Float,
	private val width: Float,
	private val height: Float,
	private val min: Float,
	private val max: Float,
	private val step: Float,
	value: Float,
	private val format: (Float) -> String,
	private val onChange: (Float) -> Unit,
	private val onRelease: () -> Unit = {},
) {
	var enabled = true
	var visible = true

	var value = value.coerceIn(min, max)
		private set

	private var dragging = false

	fun render(nvg: NanoVGManager, mouseX: Float, mouseY: Float) {
		if (!visible) return

		if (dragging) {
			if (Mouse.isButtonDown(0)) update(mouseX) else release()
		}

		val hovered = enabled && isInside(mouseX, mouseY)
		val alpha = if (!enabled) 36 else if (hovered || dragging) 104 else 76
		val ratio = if (max > min) (value - min) / (max - min) else 0f
		val accent = Shindo.getInstance().getColorManager().getCurrentColor()

		Blur.drawBlurMod(x, y, width, height, RADIUS)
		nvg.drawRoundedRect(x, y, width, height, RADIUS, Color(224, 224, 224, alpha))

		val fillWidth = width * ratio
		if (fillWidth > 0f) {
			val fillAlpha = if (enabled) 170 else 60
			nvg.save()
			nvg.scissor(x, y, fillWidth, height)
			nvg.drawGradientRoundedRect(x, y, width, height, RADIUS, withAlpha(accent.getColor1(), fillAlpha), withAlpha(accent.getColor2(), fillAlpha))
			nvg.restore()
		}

		val textColor = if (enabled) Color.WHITE else Color(255, 255, 255, 90)
		val text = nvg.getLimitText(format(value), 9f, Fonts.SEMIBOLD, width - 14f)
		nvg.drawCenteredText(text, x + width / 2f, y + height / 2f, textColor, 9f, Fonts.SEMIBOLD)
	}

	fun mouseClicked(mouseX: Float, mouseY: Float, button: Int): Boolean {
		if (!visible || !enabled || button != 0 || !isInside(mouseX, mouseY)) return false

		dragging = true
		update(mouseX)
		return true
	}

	fun mouseReleased() {
		if (dragging) release()
	}

	private fun release() {
		dragging = false
		onRelease()
	}

	private fun update(mouseX: Float) {
		val ratio = ((mouseX - x) / width).coerceIn(0f, 1f)
		var next = min + ratio * (max - min)

		if (step > 0f) {
			next = min + ((next - min) / step).roundToInt() * step
		}
		next = next.coerceIn(min, max)

		if (next != value) {
			value = next
			onChange(next)
		}
	}

	private fun isInside(mouseX: Float, mouseY: Float): Boolean {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height
	}

	private fun withAlpha(color: Color, alpha: Int): Color = Color(color.red, color.green, color.blue, alpha)

	private companion object {
		const val RADIUS = 4.5f
	}
}
