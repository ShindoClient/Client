package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.dsl.drawIcon
import com.shindoclient.dsl.drawText
import com.shindoclient.dsl.setAnimation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.gui.modmenu.settings.SettingsPanel
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.SearchUtils.isSimillar
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.awt.Color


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
		val modManager = instance.getModManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val accentColor = colorManager.getCurrentColor()

		var offsetX = 0
		var offsetY = 13f
		var index = 1
		val scrollValue = scroll.getValue()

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

			nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, defaultColor)
			nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, color1, color2)

			nvg.drawText(c.getName(), this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + offsetY + 1.5f, textColor, 9f, Fonts.MEDIUM)

			offsetX = (offsetX + (textWidth + 28)).toInt()
		}

		offsetY += 23

		for (m in modManager.getMods()) {
			if (filterMod(m)) {
				continue
			}

			if (offsetY + scrollValue + 45 > 0 && offsetY + scrollValue < this.getHeight()) {
				nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
				nvg.drawRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
				if (m.isRestricted()) {
					nvg.drawText(m.getName(), this.getX() + 56, this.getY() + offsetY + 9f, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
					nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 12, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)
					nvg.drawIcon(Lucide.Info, this.getX() + 56, this.getY() + offsetY + 23, Color(255, 145, 0), 9)
					nvg.drawText("This mod may be restricted on some servers", this.getX() + 57 + (nvg.getTextWidth(Lucide.Info, 9f, Fonts.LUCIDE)), this.getY() + offsetY + 24, Color(255, 145, 0), 9f, Fonts.REGULAR)
				} else {
					nvg.drawText(m.getName(), this.getX() + 56, this.getY() + offsetY + 15f, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)
					nvg.drawText(m.getDescription(), this.getX() + 56 + (nvg.getTextWidth(m.getName(), 13f, Fonts.MEDIUM)) + 5, this.getY() + offsetY + 17, palette.getFontColor(ColorType.NORMAL), 9, Fonts.REGULAR)
				}

				m.getAnimation().setAnimation(if (m.isToggled()) 1.0f else 0.0f, 16)

				nvg.save()
				nvg.scale((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, m.getAnimation().value)

				nvg.drawGradientRoundedRect((this.getX() + 21).toFloat(), this.getY() + offsetY + 6, 28f, 28f, 6f, applyAlpha(accentColor.getColor1(), (m.getAnimation().value * 255).toInt()), applyAlpha(accentColor.getColor2(), (m.getAnimation().value * 255).toInt()))

				nvg.restore()

				if (modManager.getSettingsByMod(m) != null) {
					nvg.drawIcon(Lucide.Settings, this.getX() + this.getWidth() - 39, this.getY() + offsetY + 13.5f, palette.getFontColor(ColorType.NORMAL), 13)
				}
			}

			index++
			offsetY += 50f
		}

		nvg.restore()
		nvg.drawVerticalGradientRect((getX() + 15).toFloat(), this.getY().toFloat(), (getWidth() - 30).toFloat(), 12f, palette.getBackgroundColor(ColorType.NORMAL), noColour) //top
		nvg.drawVerticalGradientRect((getX() + 15).toFloat(), (this.getY() + this.getHeight() - 12).toFloat(), (getWidth() - 30).toFloat(), 12f, noColour, palette.getBackgroundColor(ColorType.NORMAL)) // bottom
		nvg.restore()


		panel.draw(mouseX, mouseY, partialTicks)

		scroll.setMaxScroll((index - (if (index > 5) 5.18f else index.toFloat())) * 50)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val modManager = instance.getModManager()

		var offsetX = 0
		var offsetY = 13 + scroll.getValue()

		if (!panel.isVisible()) {
			for (c in ModCategory.entries) {
				val textWidth = nvg.getTextWidth(c.getName(), 9f, Fonts.MEDIUM)

				if (isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY - 3).toDouble(), (textWidth + 20).toDouble(), 16.0) && mouseButton == 0) {
					currentCategory = c
					scroll.reset()
				}

				offsetX = (offsetX + (textWidth + 28)).toInt()
			}

			offsetY += 23

			for (m in modManager.getMods()) {
				if (filterMod(m)) {
					continue
				}

				if (isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble()) && mouseButton == 0) {
					if (isInside(mouseX, mouseY, (this.getX() + 15).toDouble(), (this.getY() + offsetY).toDouble(), (this.getWidth() - 60).toDouble(), 40.0)) {
						m.toggle()
					}

					if (isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 44).toDouble(), (this.getY() + offsetY + 9).toDouble(), 22.0, 22.0)) {
						panel.open(m.getName(), modManager.getSettingsByMod(m).orEmpty())
					}
				}

				offsetY += 50f
			}
		}

		panel.mouseClicked(mouseX, mouseY, mouseButton)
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
}
