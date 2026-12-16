package com.shindoclient.management.addon.mod

import com.shindoclient.addon.api.hud.HudCanvas
import java.awt.Color

/** Adapts the drawing helpers of a HUD mod to the API canvas. */
class AddonHudCanvas(private val hud: AddonHudMod) : HudCanvas {
	override fun size(width: Int, height: Int) {
		hud.setWidth(width)
		hud.setHeight(height)
	}

	override fun background(width: Float, height: Float) = hud.drawBackground(width, height)

	override fun rect(x: Float, y: Float, width: Float, height: Float, argb: Int) =
		hud.drawRect(x, y, width, height, Color(argb, true))

	override fun roundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, argb: Int) =
		hud.drawRoundedRect(x, y, width, height, radius, Color(argb, true))

	override fun text(text: String, x: Float, y: Float, size: Float) = hud.drawText(text, x, y, size, hud.getHudFont(1))

	override fun text(text: String, x: Float, y: Float, size: Float, argb: Int) =
		hud.drawText(text, x, y, size, hud.getHudFont(1), Color(argb, true))

	override fun textWidth(text: String, size: Float) = hud.getTextWidth(text, size, hud.getHudFont(1))

	override fun isEditing() = hud.isEditing()
}
