package com.shindoclient.management.addon.hud

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.addon.api.hud.HudCanvas
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.management.addon.module.AddonHudEntry
import com.shindoclient.ui.hud.HudRenderer
import java.awt.Color
import net.minecraft.client.Minecraft

class AddonHudCanvas(private val entry: AddonHudEntry) : HudCanvas {
	private val scale get() = entry.getScale()

	private fun screenX(x: Float) = entry.getX() + x * scale

	private fun screenY(y: Float) = entry.getY() + y * scale

	override fun size(width: Int, height: Int) {
		entry.setWidth(width)
		entry.setHeight(height)
	}

	override fun background(width: Float, height: Float)  {
		HudRenderer.drawBackground(screenX(0f), screenY(0f), width * scale, height * scale, 6 * scale, scale)
	}

	override fun rect(x: Float, y: Float, width: Float, height: Float, argb: Int) =
		getInstance().getNanoVGManager().drawRect(screenX(x), screenY(y), width * scale, height * scale, Color(argb, true))

	override fun roundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, argb: Int) {
		if (width < 0 || height < 0) return
		getInstance().getNanoVGManager().drawRoundedRect(screenX(x), screenY(y), width * scale, height * scale, radius * scale, Color(argb, true))
	}

	override fun text(text: String, x: Float, y: Float, size: Float) = draw(text, x, y, size, HudRenderer.fontColor())

	override fun text(text: String, x: Float, y: Float, size: Float, argb: Int) = draw(text, x, y, size, Color(argb, true))

	override fun textWidth(text: String, size: Float) = getInstance().getNanoVGManager().getTextWidth(text, size, HudRenderer.font(1))

	override fun isEditing() = Minecraft.getMinecraft().currentScreen is GuiEditHUD

	private fun draw(text: String, x: Float, y: Float, size: Float, color: Color)  {
		HudRenderer.drawText(text, entry.getX().toFloat(), entry.getY().toFloat(), x, y, size, scale, HudRenderer.font(1), color)
	}

}
