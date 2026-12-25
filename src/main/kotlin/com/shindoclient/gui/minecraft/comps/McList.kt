package com.shindoclient.gui.minecraft.comps

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.utils.mouse.Scroll
import eu.shoroa.contrib.render.Blur
import java.awt.Color

class McList<T>(
	private val items: () -> List<T>,
	private val rowContent: (nvg: NanoVGManager, item: T, x: Float, y: Float, width: Float, mouseX: Int, mouseY: Int) -> Unit,
) {
	private val scroll = Scroll()

	private var top = 0f
	private var bottom = 0f
	private var screenWidth = 0f
	private var rowWidth = 0f

	private var lastClickTime = 0L
	private var lastClickIndex = -1

	var selectedIndex = -1

	val selected: T?
		get() = items().getOrNull(selectedIndex)

	private val left: Float
		get() = screenWidth / 2f - rowWidth / 2f

	fun setBounds(screenWidth: Int, top: Int, bottom: Int, rowWidth: Int) {
		this.screenWidth = screenWidth.toFloat()
		this.top = top.toFloat()
		this.bottom = bottom.toFloat()
		this.rowWidth = rowWidth.toFloat()
	}

	private fun rowY(index: Int): Float = top + PADDING + index * ROW_HEIGHT + scroll.getValue()

	private fun contentHeight(): Float = items().size * ROW_HEIGHT + PADDING * 2

	private fun indexAt(mouseX: Int, mouseY: Int): Int {
		if (mouseY < top || mouseY > bottom || mouseX < left || mouseX > left + rowWidth) return -1
		val index = items().indices.firstOrNull { mouseY >= rowY(it) && mouseY < rowY(it) + ROW_HEIGHT }
		return index ?: -1
	}

	fun render(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		val viewHeight = bottom - top
		val panelX = left - PADDING
		val panelWidth = rowWidth + PADDING * 2

		scroll.setMaxScroll((contentHeight() - viewHeight).coerceAtLeast(0f))
		scroll.onScroll()
		scroll.onAnimation()

		Blur.drawBlurRounded(panelX, top, panelWidth, viewHeight, 6f)
		nvg.drawRoundedRect(panelX, top, panelWidth, viewHeight, 6f, Color(0, 0, 0, 90))

		val accent = Shindo.getInstance().getColorManager().getCurrentColor()
		val hovered = indexAt(mouseX, mouseY)

		nvg.save()
		nvg.scissor(panelX, top, panelWidth, viewHeight)

		items().forEachIndexed { index, item ->
			val y = rowY(index)
			if (y + ROW_HEIGHT < top || y > bottom) return@forEachIndexed

			if (index == selectedIndex) {
				nvg.drawRoundedRect(left, y, rowWidth, ROW_HEIGHT - 2f, 4.5f, Color(255, 255, 255, 34))
				nvg.drawGradientOutlineRoundedRect(left, y, rowWidth, ROW_HEIGHT - 2f, 4.5f, 1.2f, accent.getColor1(), accent.getColor2())
			} else if (index == hovered) {
				nvg.drawRoundedRect(left, y, rowWidth, ROW_HEIGHT - 2f, 4.5f, Color(255, 255, 255, 18))
			}

			rowContent(nvg, item, left + 1f, y + 1f, rowWidth - 2f, mouseX, mouseY)
		}

		nvg.restore()

		nvg.drawScrollbar(left + rowWidth + PADDING + 3f, top, 3f, viewHeight, contentHeight(), -scroll.getValue(), Color(255, 255, 255, 30), Color(255, 255, 255, 120))
	}

	fun click(mouseX: Int, mouseY: Int): Click<T>? {
		val index = indexAt(mouseX, mouseY)
		if (index == -1) return null

		val now = System.currentTimeMillis()
		val doubleClick = index == lastClickIndex && now - lastClickTime < 250L
		lastClickIndex = index
		lastClickTime = now
		selectedIndex = index

		return Click(items()[index], mouseX - (left + 1f), mouseY - (rowY(index) + 1f), doubleClick)
	}

	fun ensureSelectedVisible() {
		if (selectedIndex < 0) return

		val y = rowY(selectedIndex)
		if (y < top) {
			scroll.manualScroll((top - y + PADDING).toInt())
		} else if (y + ROW_HEIGHT > bottom) {
			scroll.manualScroll(-(y + ROW_HEIGHT - bottom + PADDING).toInt())
		}
	}

	class Click<T>(val item: T, val x: Float, val y: Float, val doubleClick: Boolean)

	private companion object {
		const val ROW_HEIGHT = 36f
		const val PADDING = 4f
	}
}
