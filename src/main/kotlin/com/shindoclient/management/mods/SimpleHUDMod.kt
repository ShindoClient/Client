package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts


open class SimpleHUDMod: HUDMod {
	constructor(icon: String, nameTranslate: TranslateText, descriptionText: TranslateText, alias: String, restricted: Boolean): super(icon, nameTranslate, descriptionText, alias, restricted)

	fun draw() {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val hasIcon = getIcon() != null
		val addX = if (hasIcon) this.getTextWidth(getIcon()!!, 9.5f, Fonts.LUCIDE) + 4 else 0f

		if (getText() != null) {
			val bgWidth = (this.getTextWidth(this.getText()!!, 9f, getHudFont(1)) + 10) + addX

			this.drawBackground(bgWidth, 18f)
			this.drawText(this.getText(), 5.5f + addX, 5.5f, 9f, getHudFont(1))

			if (hasIcon) {
				this.drawText(getIcon(), 5.5f, 4f, 10.4f, Fonts.LUCIDE)
			}

			this.setWidth(bgWidth.toInt())
			this.setHeight(18)
		}
	}

	open fun getText(): String? {
		return null
	}

	open fun getIcon(): String? {
		return null
	}
}
