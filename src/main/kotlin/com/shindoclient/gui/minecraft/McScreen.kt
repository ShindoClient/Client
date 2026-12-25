package com.shindoclient.gui.minecraft

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiYesNo
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color

abstract class McScreen(protected val parent: GuiScreen?) : GuiScreen() {

	private val buttons = ArrayList<McButton>()
	private var confirmation: ((Boolean) -> Unit)? = null

	protected var tooltip: List<String>? = null

	protected abstract val title: String

	protected abstract fun onInit()

	protected abstract fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int)

	override fun initGui() {
		buttons.clear()
		onInit()
	}

	protected fun button(label: String, x: Int, y: Int, width: Int, onClick: () -> Unit): McButton {
		val button = McButton(label, x.toFloat(), y.toFloat(), width.toFloat(), 20f, Runnable { onClick() })
		buttons.add(button)
		return button
	}

	protected fun confirm(question: String, warning: String, confirmLabel: String, action: (Boolean) -> Unit) {
		confirmation = action
		mc.displayGuiScreen(GuiYesNo(this, question, warning, confirmLabel, I18n.format("gui.cancel"), 0))
	}

	protected fun expectResult(action: (Boolean) -> Unit) {
		confirmation = action
	}

	override fun confirmClicked(result: Boolean, id: Int) {
		val action = confirmation
		confirmation = null
		action?.invoke(result)
	}

	open fun close() {
		mc.displayGuiScreen(parent)
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = Shindo.getInstance()
		val nvg = instance.getNanoVGManager()
		val sr = ScaledResolution(mc)

		if (mc.theWorld == null) {
			ScreenManager.background.update(width.toFloat(), height.toFloat())
			ScreenManager.background.draw(sr, instance, nvg, partialTicks)
		} else {
			drawRect(0, 0, width, height, -0x74000000)
		}
		Blur.render(5f)

		tooltip = null

		nvg.setupAndDraw(Runnable {
			nvg.drawCenteredText(title, width / 2f, 14f, Color.WHITE, 12f, Fonts.SEMIBOLD)
			renderContent(nvg, mouseX, mouseY)
			buttons.forEach { it.render(nvg, mouseX.toFloat(), mouseY.toFloat()) }
			tooltip?.let { drawTooltip(nvg, it, mouseX, mouseY) }
		})

		super.drawScreen(mouseX, mouseY, partialTicks)
	}

	private fun drawTooltip(nvg: NanoVGManager, lines: List<String>, mouseX: Int, mouseY: Int) {
		if (lines.isEmpty()) return

		val boxWidth = lines.maxOf { nvg.getTextWidth(it, 8f, Fonts.REGULAR) } + 10f
		val boxHeight = lines.size * 10f + 8f
		val x = (mouseX + 10f).coerceAtMost(width - boxWidth - 4f).coerceAtLeast(4f)
		val y = (mouseY - 6f).coerceAtMost(height - boxHeight - 4f).coerceAtLeast(4f)

		nvg.drawRoundedRect(x, y, boxWidth, boxHeight, 4.5f, Color(12, 12, 14, 230))
		lines.forEachIndexed { index, line ->
			nvg.drawText(line, x + 5f, y + 5f + index * 10f, Color.WHITE, 8f, Fonts.REGULAR)
		}
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		for (button in buttons.toList()) {
			if (button.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)) break
		}
		super.mouseClicked(mouseX, mouseY, mouseButton)
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, state: Int) {
		for (button in buttons.toList()) {
			if (button.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), state)) break
		}
		super.mouseReleased(mouseX, mouseY, state)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_ESCAPE) close()
	}
}
