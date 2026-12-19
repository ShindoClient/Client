package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.dsl.drawIcon
import com.shindoclient.dsl.drawText
import com.shindoclient.dsl.setAnimation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.gui.modmenu.settings.SettingsPanel
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.addon.RegisteredAddon
import com.shindoclient.management.addon.module.AddonModuleEntry
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.awt.Desktop
import java.net.URI
import kotlin.math.max

class AddonCategory(parent: GuiModMenu) : Category(parent, TranslateText.ADDONS, Lucide.Puzzle, true, true) {
	private val panel = SettingsPanel(this)
	private var selected: RegisteredAddon? = null

	override fun initGui() = showList()

	override fun initCategory() = showList()

	private fun showList() {
		selected = null
		scroll.resetAll()
		panel.reset()
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val accentColor = colorManager.getCurrentColor()
		val palette = colorManager.getPalette()
		val addon = selected

		// Restored here and not on ESC, otherwise the same key press would also close the menu
		if (addon == null && !panel.isVisible()) setCanClose(true)

		var offsetY = 13f
		var contentHeight: Float

		nvg.save()
		nvg.translate(panel.pageOffset(), 0f)

		if (addon == null) {
			val addons = visibleAddons()

			offsetY += scroll.getValue()

			if (addons.isEmpty()) {
				val centerX = this.getX() + this.getWidth() / 2f
				val centerY = this.getY() + this.getHeight() / 2f
				val installed = instance.getAddonManager().getAddons().isNotEmpty()

				nvg.drawIcon(Lucide.Puzzle, centerX - 14, centerY - 30, palette.getFontColor(ColorType.NORMAL), 28)
				nvg.drawCenteredText(if (installed) "No addon matches your search" else "No addons installed", centerX, centerY + 12, palette.getFontColor(ColorType.NORMAL), 11f, Fonts.MEDIUM)

				if (!installed) {
					nvg.drawCenteredText("Put addon jars in shindo/addons and restart", centerX, centerY + 26, palette.getFontColor(ColorType.NORMAL), 9f, Fonts.REGULAR)
				}
			}

			for (a in addons) {
				drawCard(a, this.getX() + 15f, this.getY() + offsetY, this.getWidth() - 30f, this.getX() + 23f)
				offsetY += CARD_HEIGHT + CARD_GAP
			}

			contentHeight = 13 + addons.size * (CARD_HEIGHT + CARD_GAP) + 7
		} else {
			val modules = visibleModules(addon)

			offsetY += scroll.getValue()

			drawCard(addon, this.getX() + 15f, this.getY() + offsetY, this.getWidth() - 30f, this.getX() + 15f + BACK_WIDTH)
			nvg.drawIcon(Lucide.ChevronLeft, this.getX() + 22f, this.getY() + offsetY + 19, palette.getFontColor(ColorType.DARK), 14)

			offsetY += CARD_HEIGHT + 10

			for (entry in modules) {
				val module = entry.module

				nvg.drawRoundedRect(this.getX() + 15f, this.getY() + offsetY, this.getWidth() - 30f, 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
				nvg.drawRoundedRect(this.getX() + 21f, this.getY() + offsetY + 6, 28f, 28f, 6f, palette.getBackgroundColor(ColorType.NORMAL))

				entry.getAnimation().setAnimation(if (entry.isToggled()) 1.0f else 0.0f, 16)

				val value = entry.getAnimation().value

				nvg.save()
				nvg.scale(this.getX() + 21f, this.getY() + offsetY + 6, 28f, 28f, value)
				nvg.drawGradientRoundedRect(this.getX() + 21f, this.getY() + offsetY + 6, 28f, 28f, 6f, applyAlpha(accentColor.getColor1(), (value * 255).toInt()), applyAlpha(accentColor.getColor2(), (value * 255).toInt()))
				nvg.restore()

				nvg.drawText(module.name(), this.getX() + 56f, this.getY() + offsetY + 9, palette.getFontColor(ColorType.DARK), 12, Fonts.MEDIUM)
				nvg.drawText(module.category().name.lowercase().replaceFirstChar { it.uppercase() }, this.getX() + 61f + nvg.getTextWidth(module.name(), 12f, Fonts.MEDIUM), this.getY() + offsetY + 12, palette.getFontColor(ColorType.NORMAL), 8, Fonts.REGULAR)
				nvg.drawText(module.description(), this.getX() + 56f, this.getY() + offsetY + 25, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)

				if (entry.getSettings().isNotEmpty()) {
					nvg.drawIcon(Lucide.Settings, this.getX() + this.getWidth() - 39f, this.getY() + offsetY + 13.5f, palette.getFontColor(ColorType.NORMAL), 13)
				}

				offsetY += MODULE_SPACING
			}

			contentHeight = 13 + CARD_HEIGHT + 10 + modules.size * MODULE_SPACING + 3
		}

		nvg.restore()

		panel.draw(mouseX, mouseY, partialTicks)
		scroll.setMaxScroll(max(0f, contentHeight - this.getHeight()))
	}

	/** Card with icon, title, description, author and GitHub button. [textX] lets the detail header make room for its back button. */
	private fun drawCard(addon: RegisteredAddon, x: Float, y: Float, width: Float, textX: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val icon = addon.icon

		nvg.drawRoundedRect(x, y, width, CARD_HEIGHT, 8f, palette.getBackgroundColor(ColorType.DARK))

		if (icon != null) {
			nvg.drawRoundedImage(icon, textX, y + 8, ICON_SIZE, ICON_SIZE, 7f)
		} else {
			// Default icon
			val accentColor = colorManager.getCurrentColor()

			nvg.drawGradientRoundedRect(textX, y + 8, ICON_SIZE, ICON_SIZE, 7f, accentColor.getColor1(), accentColor.getColor2())
			nvg.drawIcon(Lucide.Puzzle, textX + 9, y + 17, Color.WHITE, 18)
		}

		val left = textX + ICON_SIZE + 8
		val space = x + width - left - (if (addon.github == null) 10f else GITHUB_WIDTH + 16)
		val name = nvg.getLimitText(addon.name, 13f, Fonts.MEDIUM, space - 40)

		nvg.drawText(name, left, y + 8, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
		nvg.drawText("v${addon.version}", left + nvg.getTextWidth(name, 13f, Fonts.MEDIUM) + 5, y + 11, palette.getFontColor(ColorType.NORMAL), 8, Fonts.REGULAR)
		nvg.drawText(nvg.getLimitText(addon.description, 9f, Fonts.REGULAR, space), left, y + 25, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)
		nvg.drawText(nvg.getLimitText("by ${addon.author}", 8f, Fonts.REGULAR, space), left, y + 38, palette.getFontColor(ColorType.NORMAL), 8, Fonts.REGULAR)

		// Only shown when the addon declares a GitHub page
		if (addon.github != null) {
			val buttonX = x + width - GITHUB_WIDTH - 8

			nvg.drawRoundedRect(buttonX, y + 18, GITHUB_WIDTH, 16f, 5f, palette.getBackgroundColor(ColorType.NORMAL))
			nvg.drawIcon(Lucide.ExternalLink, buttonX + 8, y + 22, palette.getFontColor(ColorType.DARK), 9)
			nvg.drawText("GitHub", buttonX + 21, y + 22.5f, palette.getFontColor(ColorType.DARK), 9, Fonts.MEDIUM)
		}
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (panel.isVisible()) {
			panel.mouseClicked(mouseX, mouseY, mouseButton)
			return
		}

		val addon = selected

		if (addon != null && (mouseButton == 1 || mouseButton == 3)) {
			showList()
			return
		}

		if (mouseButton != 0 || !isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble())) return

		var offsetY = 13 + scroll.getValue()
		val x = this.getX() + 15.0
		val width = this.getWidth() - 30.0

		if (addon == null) {
			for (a in visibleAddons()) {
				val y = this.getY() + offsetY

				if (isInside(mouseX, mouseY, x, y.toDouble(), width, CARD_HEIGHT.toDouble())) {
					if (a.github != null && isInside(mouseX, mouseY, x + width - GITHUB_WIDTH - 8, y + 18.0, GITHUB_WIDTH.toDouble(), 16.0)) {
						open(a.github)
					} else {
						showAddon(a)
					}

					return
				}

				offsetY += CARD_HEIGHT + CARD_GAP
			}

			return
		}

		val headerY = this.getY() + offsetY

		if (isInside(mouseX, mouseY, x, headerY.toDouble(), BACK_WIDTH.toDouble(), CARD_HEIGHT.toDouble())) {
			showList()
			return
		}

		if (addon.github != null && isInside(mouseX, mouseY, x + width - GITHUB_WIDTH - 8, headerY + 18.0, GITHUB_WIDTH.toDouble(), 16.0)) {
			open(addon.github)
			return
		}

		offsetY += CARD_HEIGHT + 10

		for (entry in visibleModules(addon)) {
			val y = this.getY() + offsetY

			if (entry.getSettings().isNotEmpty() && isInside(mouseX, mouseY, x + width - 29, y + 9.0, 22.0, 22.0)) {
				panel.open(entry.module.name(), entry.getSettings())
				return
			}

			if (isInside(mouseX, mouseY, x, y.toDouble(), width, 40.0)) {
				entry.toggle()
				return
			}

			offsetY += MODULE_SPACING
		}
	}

	private fun showAddon(addon: RegisteredAddon) {
		selected = addon
		scroll.resetAll()
		getSearchBox().setText("")
		setCanClose(false)
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		panel.mouseReleased(mouseX, mouseY, mouseButton)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (panel.isVisible()) {
			panel.keyTyped(typedChar, keyCode)
			return
		}

		scroll.onKey(keyCode)

		if (keyCode == Keyboard.KEY_ESCAPE) {
			// With a search active, ESC belongs to the search box
			if (selected != null && getSearchBox().getText().isEmpty() && !getSearchBox().isFocused()) showList()
		} else if (keyCode != Keyboard.KEY_DOWN && keyCode != Keyboard.KEY_UP) {
			getSearchBox().setFocused(true)
		}
	}

	private fun visibleAddons(): List<RegisteredAddon> = getInstance().getAddonManager().getAddons()
		.filter { matches(it.name, it.author, it.description) }

	private fun visibleModules(addon: RegisteredAddon): List<AddonModuleEntry> =
		addon.modules.filter { matches(it.module.name(), it.module.description()) }

	private fun matches(vararg texts: String): Boolean {
		val query = getSearchBox().getText().trim()
		return query.isEmpty() || texts.any { it.contains(query, ignoreCase = true) }
	}

	private fun open(link: URI?) {
		if (link == null) return

		try {
			Desktop.getDesktop().browse(link)
		} catch (e: Exception) {
			ShindoLogger.error("Failed to open $link", e)
		}
	}

	private companion object {
		const val CARD_HEIGHT = 52f
		const val CARD_GAP = 8f
		const val ICON_SIZE = 36f
		const val GITHUB_WIDTH = 58f
		const val BACK_WIDTH = 26f
		const val MODULE_SPACING = 48f
	}
}