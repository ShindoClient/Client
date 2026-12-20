package com.shindoclient.gui.modmenu.settings

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.dsl.drawIcon
import com.shindoclient.dsl.drawText
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.Comp
import com.shindoclient.ui.comp.Expandable
import com.shindoclient.ui.comp.impl.*
import com.shindoclient.ui.comp.impl.field.CompModTextBox
import com.shindoclient.utils.MathUtils.isOdd
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll
import org.lwjgl.input.Keyboard
import kotlin.math.max

class SettingsPanel(private val category: Category) {
	private val scroll = Scroll()
	private val animation: Animation = SmoothStepAnimation(260, 1.0)
	private val comps = ArrayList<ModuleSetting>()
	private var open = false
	private var title: String? = null

	init {
		reset()
	}

	fun reset() {
		scroll.resetAll()
		open = false
		title = null
		animation.value = 1.0
		animation.setDirection(Direction.FORWARDS)
	}

	/** True until the closing animation has finished. */
	fun isVisible() = title != null

	/** Horizontal offset of the page underneath, which slides out while the panel is open. */
	fun pageOffset(): Float = -(600 - (animation.getValue() * 600)).toFloat()

	fun open(title: String, settings: List<Setting>) {
		var offsetX = 0
		var offsetY = 44f
		var setIndex = 0
		comps.clear()

		for (s in settings) {
			when (s) {
				is BooleanSetting -> {

					val toggleButton = CompToggleButton(s)

					toggleButton.setX((category.getX() + offsetX + 168).toFloat())
					toggleButton.setY(category.getY() + offsetY + 8)
					toggleButton.setScale(0.85f)

					comps.add(ModuleSetting(s, toggleButton))
				}

				is NumberSetting -> {
					val slider = CompSlider(s)

					slider.setX((category.getX() + offsetX + 122).toFloat())
					slider.setY(category.getY() + offsetY + 13)
					slider.setWidth(75.0)

					comps.add(ModuleSetting(s, slider))
				}

				is ComboSetting -> {
					val comboBox: Comp = if (s.isDropdown()) CompDropdown(75f, s) else CompComboBox(75f, s)

					comboBox.setX((category.getX() + offsetX + 122).toFloat())
					comboBox.setY(category.getY() + offsetY + 11)

					comps.add(ModuleSetting(s, comboBox))
				}

				is ImageSetting -> {
					val imageSelect = CompImageSelect(s)

					imageSelect.setX((category.getX() + offsetX + 181).toFloat())
					imageSelect.setY(category.getY() + offsetY + 11)

					comps.add(ModuleSetting(s, imageSelect))
				}

				is SoundSetting -> {
					val soundSelect = CompSoundSelect(s)

					soundSelect.setX((category.getX() + offsetX + 181).toFloat())
					soundSelect.setY(category.getY() + offsetY + 11)

					comps.add(ModuleSetting(s, soundSelect))
				}

				is KeybindSetting -> {
					val keybind = CompKeybind(75f, s)

					keybind.setX((category.getX() + offsetX + 122).toFloat())
					keybind.setY(category.getY() + offsetY + 7)

					comps.add(ModuleSetting(s, keybind))
				}

				is TextSetting -> {
					val textBox = CompModTextBox(s)

					textBox.setX((category.getX() + offsetX + 122).toFloat())
					textBox.setY(category.getY() + offsetY + 7)
					textBox.setWidth(75f)
					textBox.setHeight(16f)

					comps.add(ModuleSetting(s, textBox))
				}

				is ColorSetting -> {
					val picker = CompColorPicker(s)

					picker.setX((category.getX() + offsetX + 98).toFloat())
					picker.setY(category.getY() + offsetY + 8.5f)
					picker.setScale(0.8f)

					comps.add(ModuleSetting(s, picker))
				}

				is CellGridSetting -> {
					val cellGrid = CompCellGrid(s)
					cellGrid.setX((category.getX() + offsetX + 98).toFloat())
					cellGrid.setY(category.getY() + offsetY + 8.5f)
					cellGrid.setScale(0.8f)
					comps.add(ModuleSetting(s, cellGrid))
				}
			}

			offsetX += 194
			setIndex++

			if (setIndex % 2 == 0) {
				offsetY += 29f
				offsetX = 0
			}
		}

		scroll.resetAll()
		this.title = title
		open = true
		category.setCanClose(false)
	}

	fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
		animation.setDirection(if (open) Direction.BACKWARDS else Direction.FORWARDS)

		if (!open && title != null && animation.isDone(Direction.FORWARDS)) {
			category.setCanClose(true)
			title = null
		}

		val title = title ?: return
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val palette = instance.getColorManager().getPalette()

		nvg.save()
		nvg.translate((animation.getValue() * 600).toFloat(), 0f)

		var setIndex = 0

		if (isInside(mouseX, mouseY, category.getX().toDouble(), category.getY().toDouble(), category.getWidth().toDouble(), category.getHeight().toDouble())) {
			scroll.onScroll()
			scroll.onAnimation()
		}

		var offsetY = 15f
		var offsetX = 0

		nvg.save()

		nvg.drawRoundedRect((category.getX() + 15).toFloat(), category.getY() + offsetY, (category.getWidth() - 30).toFloat(), (category.getHeight() - 30).toFloat(), 10f, palette.getBackgroundColor(ColorType.DARK))
		nvg.drawIcon(Lucide.ChevronLeft, category.getX() + 25, category.getY() + offsetY + 8, palette.getFontColor(ColorType.DARK), 13)
		nvg.drawText(title, category.getX() + 42, category.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
		nvg.drawIcon(Lucide.RefreshCw, category.getX() + category.getWidth() - 39, category.getY() + offsetY + 7.5f, palette.getFontColor(ColorType.DARK), 13)

		offsetY = 44f

		nvg.scissor((category.getX() + 15).toFloat(), category.getY() + offsetY, (category.getWidth() - 30).toFloat(), (category.getHeight() - 59).toFloat())
		nvg.translate(0f, scroll.getValue())

		for (s in comps) {
			s.openAnimation.setAnimation(s.openY, 16.0)

			nvg.drawText(s.setting.getName(), category.getX() + offsetX + 26, category.getY() + offsetY + 15f + s.openAnimation.value, palette.getFontColor(ColorType.DARK), 10, Fonts.MEDIUM)

			when (val c = s.comp) {
				is CompToggleButton -> {
					c.setX((category.getX() + offsetX + 168).toFloat())
					c.setY(category.getY() + offsetY + 12 + s.openAnimation.value)
					c.setScale(0.85f)
				}

				is CompSlider -> {
					c.setX((category.getX() + offsetX + 122).toFloat())
					c.setY(category.getY() + offsetY + 17 + s.openAnimation.value)
					c.setWidth(75.0)
				}

				is CompComboBox -> {
					c.setX((category.getX() + offsetX + 122).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
				}

				is CompDropdown -> {
					c.setX((category.getX() + offsetX + 122).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
				}

				is CompCellGrid -> {
					c.setX((category.getX() + offsetX + 98).toFloat())
					c.setY(category.getY() + offsetY + 12.5f + s.openAnimation.value)
					c.setScale(0.8f)
				}

				is CompKeybind -> {
					c.setX((category.getX() + offsetX + 122).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
				}

				is CompModTextBox -> {
					c.setX((category.getX() + offsetX + 122).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
					c.setWidth(75f)
					c.setHeight(16f)
				}

				is CompColorPicker -> {
					c.setX((category.getX() + offsetX + 98).toFloat())
					c.setY(category.getY() + offsetY + 12.5f + s.openAnimation.value)
					c.setScale(0.8f)
				}

				is CompImageSelect -> {
					c.setX((category.getX() + offsetX + 181).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
				}

				is CompSoundSelect -> {
					c.setX((category.getX() + offsetX + 181).toFloat())
					c.setY(category.getY() + offsetY + 11 + s.openAnimation.value)
				}
			}

			s.comp.draw(mouseX, (mouseY - scroll.getValue()).toInt(), partialTicks)

			offsetX += 194
			setIndex++

			if (setIndex % 2 == 0) {
				offsetY += 29f
				offsetX = 0
			}
		}

		nvg.restore()

		scroll.setMaxScroll(contentHeight().toFloat())
		nvg.restore()
	}

	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (open && animation.isDone(Direction.BACKWARDS)) {
			if (isInside(mouseX, mouseY, (category.getX() + 22).toDouble(), (category.getY() + 20).toDouble(), 18.0, 18.0) && mouseButton == 0) {
				open = false
			}
			val x = category.getX() - 32
			val y = category.getY() - 31
			val width = category.getWidth() + 32
			val height = category.getHeight() + 31
			if (!isInside(mouseX, mouseY, (x - 5).toDouble(), (y - 5).toDouble(), (width + 10).toDouble(), (height + 10).toDouble()) && mouseButton == 0) {
				open = false
			}

			for (s in comps) {
				if (isInside(mouseX, mouseY, category.getX().toDouble(), category.getY().toDouble(), category.getWidth().toDouble(), category.getHeight().toDouble()) && mouseButton == 0) {
					s.comp.mouseClicked(mouseX, (mouseY - scroll.getValue()).toInt(), mouseButton)

					val expandable = s.comp
					if (expandable is Expandable) {
						val diff = expandable.getOpenHeight() - s.expandedHeight

						if (diff != 0f) {
							s.expandedHeight += diff								// Pushes the settings below it, which are the next ones of the same column
							var i = comps.indexOf(s) + 2

							while (i < comps.size) {
								comps[i].openY += diff
								i += 2
							}
						}
					}
				}
			}

			if (isInside(mouseX, mouseY, (category.getX() + category.getWidth() - 41).toDouble(), (category.getY() + 15 + 6f).toDouble(), 16.0, 16.0) && mouseButton == 0) {
				for (s in comps) {
					s.setting.reset()
				}
			}
		}

		if (open && (mouseButton == 3 || mouseButton == 1)) {
			open = false
		}
	}

	fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		for (s in comps) {
			s.comp.mouseReleased(mouseX, mouseY, mouseButton)
		}
	}

	/** @return true while a keybind is being assigned, so the page must ignore the key. */
	fun keyTyped(typedChar: Char, keyCode: Int): Boolean {
		var binding = false

		for (s in comps) {
			val comp = s.comp
			if (comp is CompKeybind && comp.isBinding()) binding = true
			comp.keyTyped(typedChar, keyCode)
		}

		if (!binding && keyCode == Keyboard.KEY_ESCAPE) open = false

		return binding
	}

	private fun contentHeight(): Int {
		var oddOutput = 0
		var evenOutput = 0
		var oddTotal = 0
		var evenTotal = 0

		for (i in comps.indices) {
			if (isOdd(i + 1)) {
				oddOutput += 29
			} else {
				evenOutput += 29
			}

			val expandable = comps[i].comp
			if (expandable is Expandable) {
				val add = expandable.getOpenHeight().toInt()
				if (isOdd(i + 1)) {
					oddTotal += add
				} else {
					evenTotal += add
				}
			}
		}

		val output = max(oddOutput, evenOutput) + max(oddTotal, evenTotal)

		return max(0, output - (category.getHeight() - 72))
	}

	inner class ModuleSetting {
		internal val openAnimation = SimpleAnimation()

		internal val setting: Setting
		internal val comp: Comp
		internal var openY: Float
		internal var expandedHeight: Float

		constructor(setting: Setting, comp: Comp) {
			this.setting = setting
			this.comp = comp
			this.openY = 0f
			this.expandedHeight = 0f
		}
	}
}
