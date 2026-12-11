package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class FPSSpooferMod: Mod(Lucide.Rabbit, TranslateText.FPS_SPOOFER, TranslateText.FPS_SPOOFER_DESCRIPTION, ModCategory.OTHER, "fake", false) {

	private val multiplierSetting = NumberSetting(TranslateText.MULTIPLIER, this, 2.0, 1.0, 30.0, true)

	init {
		instance = this
	}

	fun getMultiplierSetting(): NumberSetting {
		return multiplierSetting
	}

	companion object {
		private lateinit var instance: FPSSpooferMod

		@JvmStatic
		fun getInstance(): FPSSpooferMod {
			return instance
		}
	}
}
