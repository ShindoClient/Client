package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.Comp
import com.shindoclient.ui.comp.Expandable
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.mouse.Scroll
import java.awt.Color
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class CompDropdown: Comp, Expandable {
	private val openAnimation = SimpleAnimation()
	private val scroll = Scroll()

	private val setting: ComboSetting
	private val width: Float
	private val maxVisibleItems: Int
	private var open: Boolean

	private val headerHeight = 16f
	private val itemHeight = 14f
	private val listGap = 2f
	private val listPadding = 2f

	constructor(x: Float, y: Float, width: Float, setting: ComboSetting, maxVisibleItems: Int = 6): super(x, y) {
		this.width = width
		this.maxVisibleItems = maxVisibleItems
		this.setting = setting
		this.open = false
	}

	constructor(width: Float, setting: ComboSetting, maxVisibleItems: Int = 6): super(0f, 0f) {
		this.width = width
		this.maxVisibleItems = maxVisibleItems
		this.setting = setting
		this.open = false
	}

	override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance: Shindo = Shindo.getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val accentColor = colorManager.getCurrentColor()
		val palette = colorManager.getPalette()

		openAnimation.setAnimation(if (open) 1.0f else 0.0f, 16.0)

		nvg.drawGradientRoundedRect(this.getX(), this.getY(), width, headerHeight, 4f, accentColor.getColor1(), accentColor.getColor2())
		nvg.drawCenteredText(setting.getOption().getName(), this.getX() + (width / 2) - 4, this.getY() + 9f, Color.WHITE, 8f, Fonts.REGULAR)
		nvg.drawIcon(if (open) Lucide.ChevronUp else Lucide.ChevronDown, this.getX() + width - 14, this.getY() + 3.5f, Color.WHITE, 9f)

		if (openAnimation.value <= 0.01f) {
			return
		}

		val listX = this.getX()
		val listY = getListY()
		val listHeight = getListHeight()

		nvg.save()
		nvg.intersectScissor(listX, listY, width, listHeight * openAnimation.value)

		nvg.drawCardShell(listX + 2, listY + 2, width - 4, listHeight - 4, 4f, 7, 1.5f,palette.getBackgroundColor(ColorType.NORMAL), palette.getBackgroundColor(ColorType.DARKEST))

		// Mouse wheel scrolling, only consumed while hovering the open list so other scroll areas are not affected
		if (open && getMaxScroll() > 0f && MouseUtils.isInside(mouseX, mouseY, listX.toDouble(), listY.toDouble(), width.toDouble(), listHeight.toDouble())) {
			scroll.onScroll()
		}

		scroll.setMaxScroll(getMaxScroll())
		scroll.onAnimation()

		nvg.save()
		nvg.intersectScissor(listX, listY + listPadding, width, getVisibleHeight())

		for ([index, option] in setting.getOptions().withIndex()) {
			val itemY = listY + listPadding + (index * itemHeight) + scroll.getValue()
			val selected = option == setting.getOption()
			val hovered = open && isInsideItems(mouseX, mouseY) && MouseUtils.isInside(mouseX, mouseY, listX.toDouble(), itemY.toDouble(), width.toDouble(), itemHeight.toDouble())

			if (selected) {
				nvg.drawGradientRoundedRect(listX + 2, itemY, width - 4, itemHeight, 3f, accentColor.getColor1(), accentColor.getColor2())
			} else if (hovered) {
				nvg.drawRoundedRect(listX + 2, itemY, width - 4, itemHeight, 3f, palette.getBackgroundColor(ColorType.DARK))
			}

			nvg.drawCenteredText(option.getName(), listX + (width / 2), itemY + (itemHeight / 2) + 1, if (selected) Color.WHITE else palette.getFontColor(ColorType.DARK), 8f, Fonts.REGULAR)
		}

		nvg.restore()

		// Scroll indicator
		if (getMaxScroll() > 0f) {
			val trackHeight = getVisibleHeight() - 4
			val thumbHeight = max(8f, trackHeight * (getVisibleHeight() / (setting.getOptions().size * itemHeight)))
			val thumbY = listY + listPadding + 2 + ((trackHeight - thumbHeight) * (-scroll.getValue() / getMaxScroll()))

			nvg.drawRoundedRect(listX + width - 4, thumbY, 1.5f, thumbHeight, 0.75f, palette.getFontColor(ColorType.NORMAL, 120))
		}

		nvg.restore()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton != 0) {
			return
		}

		if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), width.toDouble(), headerHeight.toDouble())) {
			open = !open

			if (open) {
				scrollToSelected()
			}

			return
		}

		if (!open) {
			return
		}

		if (isInsideItems(mouseX, mouseY)) {
			val index = floor((mouseY - (getListY() + listPadding) - scroll.getValue()) / itemHeight).toInt()

			if (index in setting.getOptions().indices) {
				setting.setOption(setting.getOptions()[index])
			}
		}

		open = false
	}

	override fun isOpen(): Boolean {
		return open
	}

	override fun getOpenHeight(): Float {
		if (!open) {
			return 0f
		}

		return getListHeight() - 5
	}

	fun setOpen(open: Boolean) {
		this.open = open
	}

	fun getSetting(): ComboSetting {
		return setting
	}

	private fun getListY(): Float {
		return this.getY() + headerHeight + listGap
	}

	private fun getVisibleCount(): Int {
		return min(setting.getOptions().size, maxVisibleItems)
	}

	private fun getVisibleHeight(): Float {
		return getVisibleCount() * itemHeight
	}

	private fun getMaxScroll(): Float {
		return max(0f, (setting.getOptions().size * itemHeight) - getVisibleHeight())
	}

	private fun getListHeight(): Float {
		return getVisibleHeight() + (listPadding * 2)
	}

	private fun isInsideItems(mouseX: Int, mouseY: Int): Boolean {
		return MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), (getListY() + listPadding).toDouble(), width.toDouble(), getVisibleHeight().toDouble())
	}

	// Opens the list with the selected option in view
	private fun scrollToSelected() {
		val index = max(0, setting.getOptions().indexOf(setting.getOption()))

		val offset = min(max((index * itemHeight) - (getVisibleHeight() / 2) + (itemHeight / 2), 0f), getMaxScroll())

		scroll.setScrollPosition(-offset)
	}
}