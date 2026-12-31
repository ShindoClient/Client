package com.shindoclient.gui.minecraft

import com.shindoclient.Shindo
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.gui.minecraft.comps.McSlider
import com.shindoclient.gui.minecraft.comps.McTextField
import com.shindoclient.gui.minecraft.views.McConfirmScreen
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.settings.GameSettings
import org.lwjgl.input.Keyboard
import java.awt.Color

abstract class McScreen(protected val parent: GuiScreen?) : GuiScreen() {

	private val buttons = ArrayList<McButton>()
	private val fields = ArrayList<McTextField>()
	private val sliders = ArrayList<McSlider>()

	protected var tooltip: List<String>? = null

	protected abstract val title: String

	protected abstract fun onInit()

	protected abstract fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int)

	override fun initGui() {
		Keyboard.enableRepeatEvents(true)
		buttons.clear()
		fields.clear()
		sliders.clear()
		onInit()
	}

	override fun onGuiClosed() {
		Keyboard.enableRepeatEvents(false)
	}

	protected fun field(x: Int, y: Int, width: Int, value: String, placeholder: String = "", maxLength: Int = 256, onChange: (String) -> Unit): McTextField {
		val field = McTextField(x.toFloat(), y.toFloat(), width.toFloat(), 20f, placeholder, onChange)
		field.setMaxStringLength(maxLength)
		field.setText(value)
		fields.add(field)
		return field
	}

	private fun focusNextField() {
		val visible = fields.filter { it.visible }
		if (visible.isEmpty()) return

		val next = visible[(visible.indexOfFirst { it.isFocused() } + 1) % visible.size]
		fields.forEach { it.setFocused(it === next) }
	}

	protected fun button(label: String, x: Int, y: Int, width: Int, onClick: () -> Unit): McButton {
		val button = McButton(label, x.toFloat(), y.toFloat(), width.toFloat(), 20f, Runnable { onClick() })
		buttons.add(button)
		return button
	}

	protected fun slider(
		x: Int,
		y: Int,
		width: Int,
		min: Float,
		max: Float,
		step: Float,
		value: Float,
		format: (Float) -> String,
		onChange: (Float) -> Unit,
		onRelease: () -> Unit = {},
	): McSlider {
		val slider = McSlider(x.toFloat(), y.toFloat(), width.toFloat(), 20f, min, max, step, value, format, onChange, onRelease)
		sliders.add(slider)
		return slider
	}

	protected fun optionButton(option: GameSettings.Options, x: Int, y: Int, width: Int, settings: GameSettings = mc.gameSettings, onChange: () -> Unit = {}): McButton {
		lateinit var button: McButton
		button = button(settings.getKeyBinding(option), x, y, width) {
			settings.setOptionValue(option, 1)
			button.label = settings.getKeyBinding(option)
			onChange()
		}
		return button
	}

	protected fun optionSlider(option: GameSettings.Options, x: Int, y: Int, width: Int, settings: GameSettings = mc.gameSettings): McSlider {
		return slider(
			x, y, width, 0f, 1f, 0f,
			option.normalizeValue(settings.getOptionFloatValue(option)),
			{ settings.getKeyBinding(option) },
			{ settings.setOptionFloatValue(option, option.denormalizeValue(it)) },
			{ settings.saveOptions() },
		)
	}

	protected fun confirm(question: String, warning: String, confirmLabel: String, action: (Boolean) -> Unit) {
		mc.displayGuiScreen(McConfirmScreen(this, question, warning, confirmLabel, action))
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
			fields.forEach { it.draw(mouseX, mouseY, partialTicks) }
			sliders.forEach { it.render(nvg, mouseX.toFloat(), mouseY.toFloat()) }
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
		if (mouseButton == 0) {
			fields.forEach { it.mouseClicked(mouseX, mouseY, mouseButton) }
		}
		sliders.forEach { it.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) }
		for (button in buttons.toList()) {
			if (button.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)) break
		}
		super.mouseClicked(mouseX, mouseY, mouseButton)
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, state: Int) {
		sliders.forEach { it.mouseReleased() }
		for (button in buttons.toList()) {
			if (button.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), state)) break
		}
		super.mouseReleased(mouseX, mouseY, state)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		when (keyCode) {
			Keyboard.KEY_ESCAPE -> close()
			Keyboard.KEY_TAB -> focusNextField()
			else -> fields.filter { it.visible && it.isFocused() }.forEach { it.type(typedChar, keyCode) }
		}
	}
}
