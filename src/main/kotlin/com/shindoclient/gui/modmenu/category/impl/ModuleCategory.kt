package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.dsl.drawCenteredIcon
import com.shindoclient.dsl.drawIcon
import com.shindoclient.dsl.drawText
import com.shindoclient.dsl.setAnimation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.gui.modmenu.category.impl.ModuleCategory.Companion.TOGGLE_SCALE
import com.shindoclient.gui.modmenu.settings.SettingsPanel
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.SearchUtils.isSimillar
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.render.GridUtils
import org.lwjgl.input.Keyboard
import java.awt.Color
import kotlin.math.max


class ModuleCategory(parent: GuiModMenu): Category(parent, TranslateText.MODULE, Lucide.Archive, true, true) {
	private var currentCategory: ModCategory? = null

	private val panel = SettingsPanel(this)

	@JvmField var noColour: Color = Color(0, 0, 0, 0)

	override fun initGui() {
		currentCategory = ModCategory.ALL
		panel.reset()
	}

	override fun initCategory() {
		scroll.resetAll()
		panel.reset()
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val accentColor = colorManager.getCurrentColor()

		var offsetX = 0
		val scrollValue = scroll.getValue()
		val mods = getVisibleMods()
		val grid = isGridLayout()

		nvg.save()
		nvg.translate(panel.pageOffset(), 0f)


		//Draw mod scene
		nvg.save()
		nvg.translate(0f, scrollValue)

		for (c in ModCategory.entries) {
			val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)
			val isCurrentCategory = c == currentCategory

			c.getBackgroundAnimation().setAnimation(if (isCurrentCategory) 1.0f else 0.0f, 16.0)

			val defaultColor = palette.getBackgroundColor(ColorType.DARK)
			val color1 = applyAlpha(accentColor.getColor1(), (c.getBackgroundAnimation().value * 255).toInt())
			val color2 = applyAlpha(accentColor.getColor2(), (c.getBackgroundAnimation().value * 255).toInt())
			val textColor = c.getTextColorAnimation().getColor(if (isCurrentCategory) Color.WHITE else palette.getFontColor(ColorType.DARK), 20)

			nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + CATEGORY_Y, textWidth + 20, 16f, 6f, defaultColor)
			nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + CATEGORY_Y, textWidth + 20, 16f, 6f, color1, color2)

			nvg.drawText(c.getName(), this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + CATEGORY_Y + 4.5f, textColor, 9f, Fonts.MEDIUM)

			offsetX = (offsetX + (textWidth + 28)).toInt()
		}

		// Layout switch button, aligned to the right of the category row
		nvg.drawRoundedRect(getLayoutButtonX(), this.getY() + CATEGORY_Y, LAYOUT_BUTTON_SIZE, LAYOUT_BUTTON_SIZE, 6f, palette.getBackgroundColor(ColorType.DARK))
		nvg.drawCenteredIcon(if (grid) Lucide.LayoutGrid else Lucide.LayoutList, getLayoutButtonX() + LAYOUT_BUTTON_SIZE / 2, this.getY() + CATEGORY_Y + LAYOUT_BUTTON_SIZE / 2, palette.getFontColor(ColorType.DARK), 10)

		mods.forEachIndexed { index, m ->
			val x = getModX(index, grid)
			val y = getModY(index, grid)
			val height = if (grid) CARD_HEIGHT else LIST_HEIGHT

			if (y + scrollValue + height > this.getY() && y + scrollValue < this.getY() + this.getHeight()) {
				m.getAnimation().setAnimation(if (m.isToggled()) 1.0f else 0.0f, 16)

				if (grid) {
					drawGridCard(m, x, y, mouseX, mouseY)
				} else {
					drawListCard(m, x, y)
				}
			}
		}

		nvg.restore()
		nvg.restore()


		panel.draw(mouseX, mouseY, partialTicks)

		scroll.setMaxScroll(max(0f, getContentHeight(mods.size, grid) - this.getHeight()))
	}

	private fun drawListCard(m: Mod, x: Float, y: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val accentColor = colorManager.getCurrentColor()

		val width = getListWidth()
		val hasSettings = instance.getModManager().getSettingsByMod(m) != null

		val toggleX = x + width - TOGGLE_MARGIN - TOGGLE_WIDTH
		val settingsX = getListSettingsX(x)
		val textLimit = (if (hasSettings) settingsX else toggleX) - 8

		nvg.drawRoundedRect(x, y, width, LIST_HEIGHT, 8f, palette.getBackgroundColor(ColorType.DARK))

		// Mod icon, where the old square toggle used to be
		nvg.drawRoundedRect(x + 6, y + 6, 28f, 28f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
		nvg.drawCenteredIcon(m.getModIcon(), x + 20, y + 20, palette.getFontColor(ColorType.DARK), 16)

		val nameY = if (m.isRestricted()) y + 9 else y + 15
		val descriptionX = x + 41 + nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM) + 5
		val description = nvg.getLimitText(m.getDescription(), 9f, Fonts.REGULAR, max(0f, textLimit - descriptionX - 8))

		nvg.drawText(m.getName(), x + 41, nameY, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
		nvg.drawText(description, descriptionX, nameY + if (m.isRestricted()) 3 else 2, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)

		if (m.isRestricted()) {
			nvg.drawIcon(Lucide.Info, x + 41, y + 23, RESTRICTED_COLOR, 9)
			nvg.drawText("This mod may be restricted on some servers", x + 42 + nvg.getTextWidth(Lucide.Info, 9f, Fonts.LUCIDE), y + 24, RESTRICTED_COLOR, 9f, Fonts.REGULAR)
		}

		if (hasSettings) {
			nvg.drawIcon(Lucide.Settings, settingsX, y + (LIST_HEIGHT - SETTINGS_SIZE) / 2, palette.getFontColor(ColorType.NORMAL), SETTINGS_SIZE)
		}

		nvg.drawToggle(toggleX, y + (LIST_HEIGHT - TOGGLE_HEIGHT) / 2, TOGGLE_SCALE, m.getAnimation().value, accentColor.getColor1(), accentColor.getColor2(), palette.getBackgroundColor(ColorType.NORMAL), palette.getBackgroundColor(ColorType.DARK))
	}

	private fun drawGridCard(m: Mod, x: Float, y: Float, mouseX: Int, mouseY: Int) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val accentColor = colorManager.getCurrentColor()

		val tileY = y + 18
		val toggleX = x + CARD_WIDTH - 4f - TOGGLE_WIDTH

		nvg.drawCardShell(x, y, CARD_WIDTH, CARD_HEIGHT, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))

		// Centered icon tile, filled with the accent gradient while the mod is enabled
		nvg.drawRoundedRect(x + 4f, y + 4f, CARD_WIDTH - 8f, CARD_HEIGHT - 32f , 8f, palette.getBackgroundColor(ColorType.NORMAL))
		nvg.drawCenteredIcon(m.getModIcon(), x + CARD_WIDTH / 2, tileY + 14 , palette.getFontColor(ColorType.DARK), 32)


		val name = nvg.getLimitText(m.getName(), 9.5f, Fonts.MEDIUM, CARD_WIDTH - 24)
		nvg.drawText(name, x + 4f, y + CARD_HEIGHT - 18f, palette.getFontColor(ColorType.DARK), 8.5f, Fonts.MEDIUM)

		if (m.isRestricted()) {
			nvg.drawIcon(Lucide.Info, x + 7f, y + 7f, RESTRICTED_COLOR, 10)
		}

		if (instance.getModManager().getSettingsByMod(m) != null) {
			nvg.drawIcon(Lucide.Settings, x + CARD_WIDTH - 18 - TOGGLE_WIDTH, y + CARD_HEIGHT - TOGGLE_HEIGHT - 6f, palette.getFontColor(ColorType.NORMAL), 11)
		}

		nvg.drawToggle(toggleX, y + CARD_HEIGHT - TOGGLE_HEIGHT - 8f,  TOGGLE_SCALE, m.getAnimation().value, accentColor.getColor1(), accentColor.getColor2(), palette.getBackgroundColor(ColorType.NORMAL), palette.getBackgroundColor(ColorType.DARK))
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (!panel.isVisible() && mouseButton == 0 && isInViewport(mouseX, mouseY)) {
			handlePageClick(mouseX, mouseY)
		}

		panel.mouseClicked(mouseX, mouseY, mouseButton)
	}

	private fun handlePageClick(mouseX: Int, mouseY: Int) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val modManager = instance.getModManager()

		// Mouse position in content space (without scroll)
		val contentY = (mouseY - scroll.getValue()).toInt()

		if (isInside(mouseX, contentY, getLayoutButtonX().toDouble(), (this.getY() + CATEGORY_Y).toDouble(), LAYOUT_BUTTON_SIZE.toDouble(), LAYOUT_BUTTON_SIZE.toDouble())) {
			switchLayout()
			return
		}

		var offsetX = 0

		for (c in ModCategory.entries) {
			val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)

			if (isInside(mouseX, contentY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + CATEGORY_Y).toDouble(), (textWidth + 20).toDouble(), 16.0)) {
				currentCategory = c
				scroll.reset()
				return
			}

			offsetX = (offsetX + (textWidth + 28)).toInt()
		}

		val grid = isGridLayout()
		val width = if (grid) CARD_WIDTH else getListWidth()
		val height = if (grid) CARD_HEIGHT else LIST_HEIGHT

		getVisibleMods().forEachIndexed { index, m ->
			val x = getModX(index, grid)
			val y = getModY(index, grid)

			if (isInside(mouseX, contentY, x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble())) {
				val settings = modManager.getSettingsByMod(m)
				val settingsX = if (grid) x + width - 21 - TOGGLE_WIDTH else getListSettingsX(x) - 4
				val settingsY = if (grid) y + height - TOGGLE_HEIGHT - 10f else y + 10
				val settingsSize = if (grid) 17.0 else 21.0

				if (settings != null && isInside(mouseX, contentY, settingsX.toDouble(), settingsY.toDouble(), settingsSize, settingsSize)) {
					panel.open(m.getName(), settings)
				} else {
					m.toggle()
				}

				return
			}
		}
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		panel.mouseReleased(mouseX, mouseY, mouseButton)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		val wasOpen = panel.isVisible()
		if (panel.keyTyped(typedChar, keyCode)) return

		if (!wasOpen) {
			scroll.onKey(keyCode)
			if (keyCode != 0xD0 && keyCode != 0xC8 && keyCode != Keyboard.KEY_ESCAPE) this.getSearchBox().setFocused(true)
		}
	}

	private fun getVisibleMods(): List<Mod> = getInstance().getModManager().getMods().filterNot { filterMod(it) }

	private fun isGridLayout(): Boolean = InternalSettingsMod.getInstance().getModLayoutSetting().getOption().getNameKey() == TranslateText.LAYOUT_GRID.getKey()

	private fun switchLayout() {
		val setting = InternalSettingsMod.getInstance().getModLayoutSetting()
		val next = if (isGridLayout()) TranslateText.LAYOUT_LIST else TranslateText.LAYOUT_GRID

		setting.setOption(setting.getOptionByNameKey(next.getKey()))
		scroll.reset()
	}

	private fun isInViewport(mouseX: Int, mouseY: Int): Boolean =
		isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble())

	private fun getLayoutButtonX(): Float = this.getX() + this.getWidth() - 15 - LAYOUT_BUTTON_SIZE

	private fun getListWidth(): Float = (this.getWidth() - 30).toFloat()

	private fun getListSettingsX(cardX: Float): Float = cardX + getListWidth() - TOGGLE_MARGIN - TOGGLE_WIDTH - 10 - SETTINGS_SIZE

	private fun getModX(index: Int, grid: Boolean): Float {
		if (!grid) return (this.getX() + 15).toFloat()

		val gridWidth = GridUtils.getGridWidth(CARD_COLUMNS, CARD_WIDTH.toInt(), CARD_PADDING.toInt())
		val startX = this.getX() + (this.getWidth() - gridWidth) / 2f

		return startX + GridUtils.getGridX(index, CARD_COLUMNS, CARD_WIDTH, CARD_PADDING)
	}

	private fun getModY(index: Int, grid: Boolean): Float {
		val offset = if (grid) {
			GridUtils.getGridY(index, CARD_COLUMNS, CARD_HEIGHT, CARD_PADDING)
		} else {
			GridUtils.getGridY(index, 1, LIST_HEIGHT, LIST_PADDING)
		}

		return this.getY() + CONTENT_Y + offset
	}

	private fun getContentHeight(total: Int, grid: Boolean): Float {
		val modsHeight = if (grid) {
			GridUtils.getGridHeight(total, CARD_COLUMNS, CARD_HEIGHT.toInt(), CARD_PADDING.toInt())
		} else {
			GridUtils.getGridHeight(total, 1, LIST_HEIGHT.toInt(), LIST_PADDING.toInt())
		}

		return CONTENT_Y + modsHeight + BOTTOM_PADDING
	}

	private fun filterMod(m: Mod): Boolean {
		if (m.isHide()) {
			return true
		}

		if (!m.getAllowed()) {
			return true
		}

		if (currentCategory != ModCategory.ALL && m.getCategory() != currentCategory) {
			return true
		}

		if (this.getSearchBox().getText().isNotEmpty() && !isSimillar(getInstance().getModManager().getWords(m), this.getSearchBox().getText())) {
			return true
		}

		return false
	}

	companion object {
		private const val CATEGORY_Y = 10f
		private const val CONTENT_Y = 36f
		private const val BOTTOM_PADDING = 13f
		private const val LAYOUT_BUTTON_SIZE = 16f

		private const val LIST_HEIGHT = 40f
		private const val LIST_PADDING = 10f
		private const val SETTINGS_SIZE = 13f
		private const val TOGGLE_SCALE = 0.85f
		private const val TOGGLE_WIDTH = 34 * TOGGLE_SCALE
		private const val TOGGLE_HEIGHT = 16 * TOGGLE_SCALE
		private const val TOGGLE_MARGIN = 10f

		private const val CARD_COLUMNS = 3
		private const val CARD_WIDTH = 128f
		private const val CARD_HEIGHT = 88f
		private const val CARD_PADDING = 8f

		private val RESTRICTED_COLOR = Color(255, 145, 0)
	}
}
