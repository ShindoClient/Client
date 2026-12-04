package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import java.awt.Color
import java.util.*

class GlintColorMod: Mod(Lucide.LAYER_24, TranslateText.GLINT_COLOR, TranslateText.GLINT_COLOR_DESCRIPTION, ModCategory.RENDER, "changeru", false) {
	private val typeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.SYNC, ArrayList<Option?>(Arrays.asList<Option?>(Option(TranslateText.SYNC), Option(TranslateText.RAINBOW), Option(TranslateText.CUSTOM))))

	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

	init {
		instance = this
	}

	val glintColor: Color?
		get() {
			val type = typeSetting.getOption()

			if (type.getTranslate() == TranslateText.SYNC) {
				val currentColor: AccentColor = Shindo.getInstance().getColorManager().getCurrentColor()

				return currentColor.getInterpolateColor()
			} else if (type.getTranslate() == TranslateText.RAINBOW) {
				return ColorUtils.getRainbow(0, 25.0, 255)
			} else if (type.getTranslate() == TranslateText.CUSTOM) {
				return ColorUtils.applyAlpha(colorSetting.getColor(), 255)
			} else {
				return Color.RED
			}
		}

	companion object {
		@JvmField val instance: GlintColorMod?
	}
}
