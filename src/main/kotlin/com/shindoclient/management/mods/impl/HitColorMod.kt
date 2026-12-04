package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventHitOverlay
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.awt.Color

class HitColorMod: Mod(Lucide.TAP_DOUBLE_24, TranslateText.HIT_COLOR, TranslateText.HIT_COLOR_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val customColorSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color(255, 0, 0), false)
	private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 0.45, 0.0, 1.0, false)

	@EventTarget
	fun onHitOverlay(event: EventHitOverlay) {
		val currentColor: AccentColor = Shindo.getInstance().getColorManager().getCurrentColor()
		val lastColor = if (customColorSetting.isToggled()) colorSetting.getColor() else currentColor.getInterpolateColor()

		event.red = lastColor.red / 255f
		event.green = lastColor.green / 255f
		event.blue = lastColor.blue / 255f
		event.alpha = alphaSetting.getValueFloat()
	}
}
