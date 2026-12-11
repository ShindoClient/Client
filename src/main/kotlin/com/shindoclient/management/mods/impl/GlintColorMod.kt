package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.ColorUtils.getRainbow
import java.awt.Color


class GlintColorMod: Mod(Lucide.Layers, TranslateText.GLINT_COLOR, TranslateText.GLINT_COLOR_DESCRIPTION, ModCategory.RENDER, "changeru", false) {
	private val typeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.SYNC, ArrayList(listOf(Option(TranslateText.SYNC), Option(TranslateText.RAINBOW), Option(TranslateText.CUSTOM))))

	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

	init {
		instance = this
	}

	fun getGlintColor(): Color? {
		val type = typeSetting.getOption().getTranslate()

		when(type) {
			TranslateText.SYNC -> {
				val currentColor = Shindo.getInstance().getColorManager().getCurrentColor()
				return currentColor.getInterpolateColor()
		    }
			TranslateText.RAINBOW -> {
				return getRainbow(0, 25.0, 255)
			}
			TranslateText.CUSTOM -> {
				return applyAlpha(colorSetting.getColor(), 255)
			}
			else -> {
				return Color.RED
			}
		}
	}

	companion object {
		private lateinit var instance: GlintColorMod

		@JvmStatic
		fun getInstance(): GlintColorMod {
			return instance
		}
	}
}
