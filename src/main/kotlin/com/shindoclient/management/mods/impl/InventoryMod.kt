package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.util.*


class InventoryMod: Mod(Lucide.Grid, TranslateText.INVENTORY, TranslateText.INVENTORY_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val animationSetting: BooleanSetting = BooleanSetting(TranslateText.ANIMATION, this, false)
	private val animationTypeSetting: ComboSetting = ComboSetting(TranslateText.ANIMATION_TYPE, this, TranslateText.NORMAL, ArrayList(listOf(Option(TranslateText.NORMAL), Option(TranslateText.BACKIN))))
	private val backgroundSetting: BooleanSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)
	private val preventPotionShiftSetting: BooleanSetting = BooleanSetting(TranslateText.PREVENT_POTION_SHIFT, this, true)
	private val particleSetting: BooleanSetting = BooleanSetting(TranslateText.PARTICLE, this, false)

	init {
		instance = this
	}

	fun getAnimationSetting(): BooleanSetting {
		return animationSetting
	}

	fun getAnimationTypeSetting(): ComboSetting {
		return animationTypeSetting
	}

	fun getBackgroundSetting(): BooleanSetting {
		return backgroundSetting
	}

	fun getPreventPotionShiftSetting(): BooleanSetting {
		return preventPotionShiftSetting
	}

	fun getParticleSetting(): BooleanSetting {
		return particleSetting
	}

	companion object {
		private lateinit var instance: InventoryMod

		@JvmStatic
		fun getInstance(): InventoryMod {
			return instance
		}
	}

}
