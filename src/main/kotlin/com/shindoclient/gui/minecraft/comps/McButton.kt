package com.shindoclient.gui.minecraft.comps

import com.shindoclient.gui.widget.WidgetButtonBase
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import eu.shoroa.contrib.render.Blur
import java.awt.Color

class McButton(
	var label: String,
	x: Float,
	y: Float,
	width: Float,
	height: Float,
	onClick: Runnable,
) : WidgetButtonBase(x, y, width, height, onClick) {

	var enabled = true
	var visible = true

	override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
		if (!visible) return
		super.render(renderer, mouseX, mouseY)

		val hover = if (enabled) hoverAnimation.linearValue.coerceIn(0f, 1f) else 0f
		val alpha = if (enabled) 76 + (hover * 52).toInt() else 36
		val textColor = if (enabled) Color.WHITE else Color(255, 255, 255, 90)

		Blur.drawBlurMod(getBounds(), 4.5f)
		renderer.drawRoundedRect(getBounds(), 4.5f, Color(224, 224, 224, alpha))

		val text = renderer.getLimitText(label, 9f, Fonts.SEMIBOLD, getWidth() - 14f)
		renderer.drawCenteredText(text, getX() + getWidth() / 2f, getY() + getHeight() / 2f, textColor, 9f, Fonts.SEMIBOLD)
	}

	override fun mouseClicked(mouseX: Float, mouseY: Float, button: Int): Boolean {
		return visible && enabled && super.mouseClicked(mouseX, mouseY, button)
	}

	override fun mouseReleased(mouseX: Float, mouseY: Float, button: Int): Boolean {
		return visible && enabled && super.mouseReleased(mouseX, mouseY, button)
	}
}
