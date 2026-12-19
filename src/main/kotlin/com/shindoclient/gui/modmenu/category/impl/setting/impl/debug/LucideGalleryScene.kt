package com.shindoclient.gui.modmenu.category.impl.setting.impl.debug

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.dsl.byName
import com.shindoclient.dsl.names
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.impl.field.CompSearchBox
import com.shindoclient.utils.IOUtils.copyStringToClipboard
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll
import org.lwjgl.input.Keyboard
import kotlin.math.max
import kotlin.math.min

@Suppress("PrivatePropertyName")
class LucideGalleryScene(parent: SettingCategory): SettingScene(parent, TranslateText.ICON_GALLERY_TITLE, TranslateText.ICON_GALLERY_DESCRIPTION, Lucide.LayoutGrid, (ShindoMeta.BUILD_TYPE == ShindoMeta.Type.DEV)) {

	private val searchBox = CompSearchBox()
	private val gridScroll = Scroll()

	private var icons: List<GalleryIcon> = emptyList()
	private var appliedQuery = ""
	private var copiedConstant = ""
	private var copiedAt = 0L

	override fun initGui() {
		if (!shouldShow()) return

		searchBox.setText("")
		searchBox.setFocused(false)
		gridScroll.resetAll()
		appliedQuery = ""
		icons = GALLERY_ICONS
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val accent = colorManager.getCurrentColor()

		val cardColor = palette.getBackgroundColor(ColorType.DARK)
		val primaryFont = palette.getFontColor(ColorType.DARK)
		val secondaryFont = palette.getFontColor(ColorType.NORMAL)

		val x = getX().toFloat()
		val y = getY().toFloat()
		val width = getWidth().toFloat()

		searchBox.setPosition(x, y, width, SEARCH_HEIGHT.toFloat())
		searchBox.draw(mouseX, mouseY, partialTicks)
		applyQuery()

		val columns = columns()
		val cellWidth = cellWidth(columns)
		val cellHeight = CELL_HEIGHT.toFloat()
		val rowStride = (CELL_HEIGHT + GAP).toFloat()
		val gridTop = gridTop().toFloat()
		val gridHeight = gridHeight().toFloat()
		val rows = (icons.size + columns - 1) / columns

		gridScroll.onScroll()
		gridScroll.onAnimation()
		gridScroll.setMaxScroll(max(0f, rows * rowStride - GAP - gridHeight))

		val hovered = indexAt(mouseX, mouseY)
		val info = when {
			System.currentTimeMillis() - copiedAt < COPIED_FEEDBACK_MS -> "Copied $copiedConstant"
			hovered >= 0 -> icons[hovered].constant
			else -> "${icons.size} icons, Lucide ${Lucide.VERSION}, click to copy the constant"
		}
		nvg.drawText(info, x + 2f, y + SEARCH_HEIGHT + 6f, secondaryFont, 7.5f, Fonts.REGULAR)

		nvg.save()
		nvg.scissor(x, gridTop, width, gridHeight)

		if (icons.isEmpty()) {
			nvg.drawCenteredText("No icons found", x + width / 2f, gridTop + 30f, secondaryFont, 9f, Fonts.REGULAR)
		}

		val offset = -gridScroll.getValue()
		val firstRow = max(0, (offset / rowStride).toInt())
		val lastRow = min(rows - 1, ((offset + gridHeight) / rowStride).toInt())

		for (row in firstRow..lastRow) {
			for (column in 0 until columns) {
				val index = row * columns + column
				if (index >= icons.size) break

				val icon = icons[index]
				val cellX = x + column * (cellWidth + GAP)
				val cellY = gridTop + row * rowStride - offset
				val centerX = cellX + cellWidth / 2f

				nvg.drawRoundedRect(cellX, cellY, cellWidth, cellHeight, 6f, cardColor)

				if (index == hovered) {
					nvg.drawGradientOutlineRoundedRect(cellX, cellY, cellWidth, cellHeight, 6f, 1.2f, accent.getColor1(), accent.getColor2())
				}

				nvg.drawCenteredIcon(icon.glyph, centerX, cellY + 18f, primaryFont, ICON_SIZE)
				nvg.drawCenteredText(labelFor(nvg, icon, cellWidth), centerX, cellY + cellHeight - 11f, secondaryFont, LABEL_SIZE, Fonts.REGULAR)
			}
		}

		nvg.restore()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		searchBox.mouseClicked(mouseX, mouseY, mouseButton)

		if (mouseButton != 0) return

		val index = indexAt(mouseX, mouseY)
		if (index >= 0) {
			copiedConstant = icons[index].constant
			copiedAt = System.currentTimeMillis()
			copyStringToClipboard(copiedConstant)
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_ESCAPE) {
			if (isCapturingInput()) {
				searchBox.setText("")
				searchBox.setFocused(false)
			}
			return
		}

		if (keyCode != Keyboard.KEY_UP && keyCode != Keyboard.KEY_DOWN) {
			searchBox.setFocused(true)
		}

		searchBox.keyTyped(typedChar, keyCode)
		gridScroll.onKey(keyCode)
	}

	override fun isCapturingInput(): Boolean {
		return searchBox.isFocused() || searchBox.getText().isNotEmpty()
	}

	private fun applyQuery() {
		val query = searchBox.getText().trim().lowercase()
		if (query == appliedQuery) return

		appliedQuery = query
		icons = if (query.isEmpty()) GALLERY_ICONS else GALLERY_ICONS.filter { query in it.name }
		gridScroll.resetAll()
	}

	private fun labelFor(nvg: NanoVGManager, icon: GalleryIcon, cellWidth: Float): String {
		if (icon.labelWidth != cellWidth) {
			icon.label = nvg.getLimitText(icon.name, LABEL_SIZE, Fonts.REGULAR, cellWidth - 8f)
			icon.labelWidth = cellWidth
		}
		return icon.label
	}

	private fun columns(): Int {
		return max(1, (getWidth() + GAP) / (MIN_CELL_WIDTH + GAP))
	}

	private fun cellWidth(columns: Int): Float {
		return (getWidth() - GAP * (columns - 1)).toFloat() / columns
	}

	private fun gridTop(): Int {
		return getY() + GRID_OFFSET
	}

	private fun gridHeight(): Int {
		return getHeight() + PANEL_PADDING - GRID_OFFSET
	}

	private fun indexAt(mouseX: Int, mouseY: Int): Int {
		if (!isInside(mouseX, mouseY, getX().toDouble(), gridTop().toDouble(), getWidth().toDouble(), gridHeight().toDouble())) return -1

		val columns = columns()
		val cellWidth = cellWidth(columns)
		val localX = (mouseX - getX()).toFloat()
		val localY = mouseY - gridTop() - gridScroll.getValue()
		if (localY < 0f) return -1

		val column = (localX / (cellWidth + GAP)).toInt()
		val row = (localY / (CELL_HEIGHT + GAP)).toInt()
		if (column >= columns) return -1

		// Ignore the gaps between cells.
		if (localX - column * (cellWidth + GAP) > cellWidth || localY - row * (CELL_HEIGHT + GAP) > CELL_HEIGHT) return -1

		val index = row * columns + column
		return if (index < icons.size) index else -1
	}

	private companion object {
		const val SEARCH_HEIGHT = 20
		const val GRID_OFFSET = 42
		const val PANEL_PADDING = 15
		const val GAP = 6
		const val MIN_CELL_WIDTH = 58
		const val CELL_HEIGHT = 50
		const val ICON_SIZE = 16f
		const val LABEL_SIZE = 6f
		const val COPIED_FEEDBACK_MS = 1500L
	}

	private class GalleryIcon(val name: String, val glyph: String, val constant: String) {
		var label: String = name
		var labelWidth: Float = -1f
	}

	private val GALLERY_ICONS: List<GalleryIcon> by lazy {
		Lucide.names.sorted().mapNotNull { name ->
			val glyph = Lucide.byName(name) ?: return@mapNotNull null
			val constant = name.split('-').joinToString("") { part -> part.replaceFirstChar { it.uppercaseChar() } }
			GalleryIcon(name, glyph, "Lucide.$constant")
		}
	}
}