package com.shindoclient.gui.minecraft.views

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import net.minecraft.util.IChatComponent
import java.awt.Color

class McDisconnectedScreen(
	parent: GuiScreen?,
	private val reason: String,
	private val message: IChatComponent,
) : McScreen(parent) {

	private var lines: List<String> = emptyList()
	private var textTop = 0f

	override val title: String
		get() = ""

	override fun onInit() {
		lines = McText.wrap(Shindo.getInstance().getNanoVGManager(), message.formattedText, width - 50f, 9f)
		textTop = (height / 2f - lines.size * LINE_HEIGHT / 2f).coerceAtLeast(40f)

		val buttonY = (textTop + lines.size * LINE_HEIGHT + 12f).toInt().coerceAtMost(height - 28)
		button(I18n.format("gui.toMenu"), width / 2 - 100, buttonY, 200) { close() }
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		McText.drawCentered(nvg, reason, width / 2f, textTop - 22f, width - 20f, Color(190, 190, 190), 11f)
		lines.forEachIndexed { index, line ->
			McText.drawCentered(nvg, line, width / 2f, textTop + index * LINE_HEIGHT, width - 20f, Color.WHITE, 9f)
		}
	}

	private companion object {
		const val LINE_HEIGHT = 11f
	}
}
