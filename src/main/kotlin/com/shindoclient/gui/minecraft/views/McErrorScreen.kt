package com.shindoclient.gui.minecraft.views

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import java.awt.Color

class McErrorScreen(
	parent: GuiScreen?,
	private val heading: String,
	private val message: String,
) : McScreen(parent) {

	private var lines: List<String> = emptyList()

	override val title: String
		get() = ""

	override fun onInit() {
		lines = McText.wrap(Shindo.getInstance().getNanoVGManager(), message, width - 50f, 9f)

		val buttonY = (92f + lines.size * 11f + 16f).toInt().coerceAtMost(height - 28)
		button(I18n.format("gui.back"), width / 2 - 100, buttonY, 200) { close() }
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		nvg.drawCenteredText(heading, width / 2f, 72f, Color(255, 85, 85), 12f, Fonts.SEMIBOLD)
		lines.forEachIndexed { index, line ->
			McText.drawCentered(nvg, line, width / 2f, 92f + index * 11f, width - 20f, Color.WHITE, 9f)
		}
	}
}
