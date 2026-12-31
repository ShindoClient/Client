package com.shindoclient.gui.minecraft.views

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import java.awt.Color

class McConfirmOpenLinkScreen(
	parent: GuiScreen?,
	private val question: String,
	private val link: String,
	private val showWarning: Boolean,
	private val onResult: (Boolean) -> Unit,
) : McScreen(parent) {

	private var linkLines: List<String> = emptyList()
	private var warningLines: List<String> = emptyList()

	override val title: String
		get() = ""

	override fun onInit() {
		val nvg = Shindo.getInstance().getNanoVGManager()
		linkLines = McText.wrap(nvg, link, width - 50f, 9f)
		warningLines = if (showWarning) McText.wrap(nvg, I18n.format("chat.link.warning"), width - 50f, 9f) else emptyList()

		val buttonY = height / 6 + 96
		button(I18n.format("gui.yes"), width / 2 - 155, buttonY, 100) { onResult(true) }
		button(I18n.format("chat.copy"), width / 2 - 50, buttonY, 100) {
			setClipboardString(link)
			onResult(false)
		}
		button(I18n.format("gui.no"), width / 2 + 55, buttonY, 100) { onResult(false) }
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		McText.drawCentered(nvg, question, width / 2f, 70f, width - 20f, Color.WHITE, 11f)

		linkLines.forEachIndexed { index, line ->
			McText.drawCentered(nvg, line, width / 2f, 90f + index * 11f, width - 20f, Color(190, 190, 190), 9f)
		}

		val warningTop = 90f + linkLines.size * 11f + 8f
		warningLines.forEachIndexed { index, line ->
			McText.drawCentered(nvg, line, width / 2f, warningTop + index * 11f, width - 20f, Color(255, 204, 76), 9f)
		}
	}

	override fun close() {
		onResult(false)
	}
}
