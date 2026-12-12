package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class SlowSwingMod: Mod(Lucide.Turtle, TranslateText.SLOW_SWING, TranslateText.SLOW_SWING_DESCRIPTION, ModCategory.PLAYER, "", false) {

	private val delaySetting = NumberSetting(TranslateText.DELAY, this, 14.0, 2.0, 20.0, true)

	init {
		instance = this
	}

	fun getDelaySetting(): NumberSetting {
		return delaySetting
	}

	companion object {
		private lateinit var instance: SlowSwingMod

		@JvmStatic
		fun getInstance(): SlowSwingMod = instance
	}
}
