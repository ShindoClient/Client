package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.Language
import com.shindoclient.management.language.LanguageManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.ext.drawIcon
import com.shindoclient.utils.ext.drawRoundedImage
import com.shindoclient.utils.ext.drawText
import com.shindoclient.utils.ext.setAnimation
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll


class LanguageScene(parent: SettingCategory): SettingScene(parent, TranslateText.LANGUAGE, TranslateText.LANGUAGE_DESCRIPTION, Lucide.Globe, true) {

	private val languageScroll = Scroll()

	override fun initGui() {
		languageScroll.resetAll()
	}


	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val palette = instance.getColorManager().getPalette()
		val currentColor = instance.getColorManager().getCurrentColor()
		val languageManager: LanguageManager = instance.getLanguageManager()

		var offsetY = 0f

		nvg.scissor(this.getX().toFloat(), (this.getY() - 15).toFloat(), this.getWidth().toFloat(), (this.getHeight() + 45).toFloat())
		nvg.translate(0f, languageScroll.getValue())

		Language.entries.forEach { lang ->
			nvg.drawRoundedRect(this.getX().toFloat(), this.getY() + offsetY, this.getWidth().toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
			nvg.drawRoundedImage(lang.getFlag(), this.getX() + 6, this.getY() + offsetY + 6, 3 * 14, 2 * 14, 4)
			nvg.drawText(lang.getName(), this.getX() + 56, this.getY() + offsetY + 15f, palette.getFontColor(ColorType.DARK), 13, Fonts.MEDIUM)

			lang.getAnimation().setAnimation(if (lang == languageManager.getCurrentLanguage()) 1.0f else 0.0f, 16)

			nvg.drawIcon(Lucide.Check, this.getX() + this.getWidth() - 28, this.getY() + 12 + offsetY, applyAlpha(palette.getFontColor(ColorType.DARK).rgb, (lang.getAnimation().value * 255).toInt()), 16)

			offsetY += 50f
		}

		languageScroll.onScroll()
		languageScroll.onAnimation()
		languageScroll.setMaxScroll((Language.entries.size - 5.25f) * 50)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val instance = getInstance()
		val languageManager: LanguageManager = instance.getLanguageManager()

		var offsetY = 0 + languageScroll.getValue()
		if (!isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() - 15).toDouble(), this.getWidth().toDouble(), (this.getHeight() + 45).toDouble())) {
			return
		}
		Language.entries.forEach { lang ->
			if (isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() + offsetY).toDouble(), this.getWidth().toDouble(), 40.0) && mouseButton == 0) {
				languageManager.setCurrentLanguage(lang)
			}

			offsetY += 50f
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		languageScroll.onKey(keyCode)
	}
}
