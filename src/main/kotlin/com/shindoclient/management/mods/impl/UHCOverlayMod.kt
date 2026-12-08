package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.nanovg.font.lucide.Lucide


class UHCOverlayMod: Mod(Lucide.FOOD_APPLE_24, TranslateText.UHC_OVERLAY, TranslateText.UHC_OVERLAY_DESCRIPTION, ModCategory.RENDER, "", false) {


	private val goldIngotScaleSetting = NumberSetting(TranslateText.GOLD_INGOT_SCALE, this, 1.5, 1.0, 5.0, false)
	private val goldNuggetScaleSetting = NumberSetting(TranslateText.GOLD_NUGGET_SCALE, this, 1.5, 1.0, 5.0, false)
	private val goldOreScaleSetting = NumberSetting(TranslateText.GOLD_ORE_SCALE, this, 1.5, 1.0, 5.0, false)
	private val goldAppleScaleSetting = NumberSetting(TranslateText.GOLD_APPLE_SCALE, this, 1.5, 1.0, 5.0, false)
	private val skullScaleSetting = NumberSetting(TranslateText.SKULL_SCALE, this, 1.5, 1.0, 5.0, false)

	init {
		instance = this
	}



	fun getGoldIngotScaleSetting(): NumberSetting {
		return goldIngotScaleSetting
	}

	fun getGoldNuggetScaleSetting(): NumberSetting {
		return goldNuggetScaleSetting
	}

	fun getGoldOreScaleSetting(): NumberSetting {
		return goldOreScaleSetting
	}

	fun getGoldAppleScaleSetting(): NumberSetting {
		return goldAppleScaleSetting
	}

	fun getSkullScaleSetting(): NumberSetting {
		return skullScaleSetting
	}

	companion object {
		private lateinit var instance: UHCOverlayMod

		@JvmStatic
		fun getInstance(): UHCOverlayMod {
			return instance
		}
	}
}
