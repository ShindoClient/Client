package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class TimeChangerMod: Mod(Lucide.GlobeClock, TranslateText.TIME_CHANGER, TranslateText.TIME_CHANGER_DESCRIPTION, ModCategory.WORLD, "weather", false) {

	private val timeSetting = NumberSetting(TranslateText.TIME, this, 12.0, 0.0, 24.0, false)

	init {
		instance = this
	}

	fun getTimeSetting(): NumberSetting {
		return timeSetting
	}

	companion object {
		private lateinit var instance: TimeChangerMod

		@JvmStatic
		fun getInstance(): TimeChangerMod {
			return instance
		}
	}
}
