package com.shindoclient.gui.minecraft.views

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import java.awt.Color

class McConfirmScreen(
	parent: GuiScreen?,
	private val question: String,
	private val warning: String,
	private val confirmLabel: String,
	private val action: (Boolean) -> Unit,
	private val cancelLabel: String = I18n.format("gui.cancel"),
) : McScreen(parent) {

	private var lines: List<String> = emptyList()

	override val title: String
		get() = ""

	override fun onInit() {
		lines = McText.wrap(Shindo.getInstance().getNanoVGManager(), warning, width - 50f, 9f)

		button(confirmLabel, width / 2 - 155, height / 6 + 96, 150) { action(true) }
		button(cancelLabel, width / 2 + 5, height / 6 + 96, 150) { action(false) }
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		McText.drawCentered(nvg, question, width / 2f, 70f, width - 20f, Color.WHITE, 11f)
		lines.forEachIndexed { index, line ->
			McText.drawCentered(nvg, line, width / 2f, 90f + index * 11f, width - 20f, Color(190, 190, 190), 9f)
		}
	}

	override fun close() {
		action(false)
	}
}
