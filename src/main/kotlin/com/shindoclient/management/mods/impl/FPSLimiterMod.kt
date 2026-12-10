package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class FPSLimiterMod: Mod(Lucide.Lock, TranslateText.FPS_LIMITER, TranslateText.FPS_LIMITER_DESCRIPTION, ModCategory.OTHER, "", false) {

	private val limitMaxFpsSetting = BooleanSetting(TranslateText.LIMIT_MAX_FPS, this, true)
	private val maxFpsSetting = NumberSetting(TranslateText.MAX_FPS, this, 480.0, 240.0, 1440.0, true)
	private val limitGuiFps = BooleanSetting(TranslateText.LIMIT_GUI_FPS, this, true)
	private val guiFpsSetting = NumberSetting(TranslateText.GUI_FPS, this, 30.0, 1.0, 240.0, true)

	init {
		instance = this
	}

	fun getMaxFpsSetting(): NumberSetting {
		return maxFpsSetting
	}

	fun getLimitGuiFps(): BooleanSetting {
		return limitGuiFps
	}

	fun getGuiFpsSetting(): NumberSetting {
		return guiFpsSetting
	}

	fun getLimitMaxFpsSetting(): BooleanSetting {
		return limitMaxFpsSetting
	}

	companion object {
		private var instance: FPSLimiterMod? = null

		@JvmStatic
		fun getInstance(): FPSLimiterMod? {
			return instance
		}
	}
}
