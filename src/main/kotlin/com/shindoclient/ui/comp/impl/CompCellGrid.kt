package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.settings.impl.CellGridSetting
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.Comp
import com.shindoclient.ui.comp.Expandable
import com.shindoclient.utils.mouse.MouseUtils.isInside
import kotlin.math.floor
import kotlin.math.max


class CompCellGrid: Comp, Expandable {
	private val openAnimation = SimpleAnimation()

	private val setting: CellGridSetting
	private var open: Boolean
	private var scale: Float
	private var dragging: Boolean
	private var paintValue: Boolean

	constructor(x: Float, y: Float, setting: CellGridSetting): super(x, y) {
		this.setting = setting
		this.open = false
		this.scale = 1.0f
		this.dragging = false
		this.paintValue = false
	}

	constructor(setting: CellGridSetting): super(0f, 0f) {
		this.setting = setting
		this.open = false
		this.scale = 1.0f
		this.dragging = false
		this.paintValue = false
	}

	override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val accentColor = colorManager.getCurrentColor()
		val palette = colorManager.getPalette()

		openAnimation.setAnimation(if (open) 1.1f else 0.0f, 16.0)

		val columns = setting.getColumns()
		val rows = setting.getRows()
		val cellSize = getCellSize()
		val gap = 1f * scale
		val padding = 2f * scale
		val buttonSize = 16 * scale

		val hoverColumn = getColumnAt(mouseX)
		val hoverRow = getRowAt(mouseY)

		if (dragging && open && hoverColumn != -1 && hoverRow != -1) {
			setting.setCell(hoverColumn, hoverRow, paintValue)
		}

		// Preview button, always visible
		val previewX = this.getX() + (106 * scale)
		val previewPadding = 2.5f * scale
		val previewCellSize = (buttonSize - (previewPadding * 2)) / max(columns, rows)

		nvg.drawRoundedRect(previewX, this.getY(), buttonSize, buttonSize, 4f, palette.getBackgroundColor(ColorType.NORMAL))

		for (r in 0 until rows) {
			for (c in 0 until columns) {
				if (setting.isCell(c, r)) {
					nvg.drawRect(previewX + previewPadding + (c * previewCellSize), this.getY() + previewPadding + (r * previewCellSize), previewCellSize, previewCellSize, palette.getFontColor(ColorType.DARK))
				}
			}
		}

		if (openAnimation.value <= 0.1f) {
			return
		}

		// Clear button
		val clearX = getClearX()
		val iconSize = 9f

		nvg.drawRoundedRect(clearX, this.getY(), buttonSize, buttonSize, 4f, palette.getBackgroundColor(ColorType.NORMAL))
		nvg.drawCenteredIcon(Lucide.Eraser, clearX + (buttonSize / 2), this.getY() + (buttonSize * 0.75f) - (nvg.getTextHeight(Lucide.Eraser, iconSize, Fonts.LUCIDE) / 2), palette.getFontColor(ColorType.NORMAL), iconSize)

		// Grid
		nvg.save()
		nvg.translate(0f, 20 * scale)
		nvg.scale(this.getX(), this.getY(), getGridSize(), 0f, max(0f, openAnimation.value - 0.1f))

		nvg.drawRoundedRect(this.getX() - padding, this.getY() - padding, (columns * cellSize) + (padding * 2), (rows * cellSize) + (padding * 2), 4f * scale, palette.getBackgroundColor(ColorType.NORMAL))

		for (r in 0 until rows) {
			for (c in 0 until columns) {
				val cellX = this.getX() + (c * cellSize)
				val cellY = this.getY() + (r * cellSize)

				if (setting.isCell(c, r)) {
					nvg.drawRoundedRect(cellX, cellY, cellSize - gap, cellSize - gap, 1.2f * scale, accentColor.getColor1())
				} else if (open && c == hoverColumn && r == hoverRow) {
					nvg.drawRoundedRect(cellX, cellY, cellSize - gap, cellSize - gap, 1.2f * scale, palette.getFontColor(ColorType.NORMAL, 70))
				} else {
					nvg.drawRoundedRect(cellX, cellY, cellSize - gap, cellSize - gap, 1.2f * scale, palette.getBackgroundColor(ColorType.DARK))
				}
			}
		}

		// Marks the center cell, so the user knows where the crosshair is centered
		if (columns % 2 == 1 && rows % 2 == 1) {
			nvg.drawOutlineRoundedRect(this.getX() + ((columns / 2) * cellSize), this.getY() + ((rows / 2) * cellSize), cellSize - gap, cellSize - gap, 1.2f * scale, 0.6f * scale, palette.getFontColor(ColorType.NORMAL, 110))
		}

		nvg.restore()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton != 0) {
			return
		}
		if (isInsideOpen(mouseX, mouseY)) {
			open = !open
			dragging = false

			return
		}

		if (!open) {
			return
		}

		if (isInside(mouseX, mouseY, getClearX().toDouble(), this.getY().toDouble(), (16 * scale).toDouble(), (16 * scale).toDouble())) {
			setting.clear()

			return
		}

		val column = getColumnAt(mouseX)
		val row = getRowAt(mouseY)

		if (column != -1 && row != -1) {
			paintValue = !setting.isCell(column, row)
			dragging = true

			setting.setCell(column, row, paintValue)
		}
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		dragging = false
	}

	override fun isOpen(): Boolean {
		return open
	}

	override fun getOpenHeight(): Float {
		if (!open) {
			return 0f
		}

		return (20 * scale) + (setting.getRows() * getCellSize()) - 16
	}

	fun setOpen(open: Boolean) {
		this.open = open
	}

	fun getScale(): Float {
		return scale
	}

	fun setScale(scale: Float) {
		this.scale = scale
	}

	fun getSetting(): CellGridSetting {
		return setting
	}

	fun isInsideOpen(mouseX: Int, mouseY: Int): Boolean {
		return isInside(mouseX, mouseY, (this.getX() + (106 * scale)).toDouble(), this.getY().toDouble(), (16 * scale).toDouble(), (16 * scale).toDouble())
	}

	private fun getGridSize(): Float {
		return 100 * scale
	}

	private fun getCellSize(): Float {
		return getGridSize() / max(setting.getColumns(), setting.getRows())
	}

	private fun getClearX(): Float {
		return this.getX() + (106 * scale) - (20 * scale)
	}

	private fun getColumnAt(mouseX: Int): Int {
		val column = floor((mouseX - this.getX()) / getCellSize()).toInt()

		return if (column in 0 until setting.getColumns()) column else -1
	}

	private fun getRowAt(mouseY: Int): Int {
		val row = floor((mouseY - (this.getY() + (20 * scale))) / getCellSize()).toInt()

		return if (row in 0 until setting.getRows()) row else -1
	}
}