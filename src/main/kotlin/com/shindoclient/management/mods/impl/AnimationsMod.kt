package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class AnimationsMod: Mod(Lucide.Opacity, TranslateText.OLD_ANIMATION, TranslateText.OLD_ANIMATION_DESCRIPTION, ModCategory.RENDER, "oldoam1.7smoothsneak", false) {

	private val blockHitSetting = BooleanSetting(TranslateText.BLOCK_HIT, this, true)
	private val pushingSetting = BooleanSetting(TranslateText.PUSHING, this, true)
	private val pushingParticleSetting = BooleanSetting(TranslateText.PUSHING_PARTICLES, this, true)
	private val sneakSetting = BooleanSetting(TranslateText.SNEAK, this, true)
	private val smoothSneakSetting = BooleanSetting(TranslateText.SNEAKSMOOTH, this, false)
	private val smoothSneakSpeedSetting = NumberSetting(TranslateText.SMOOTH_SPEED, this, 6.0, 0.5, 20.0, false)
	private val healthSetting = BooleanSetting(TranslateText.HEALTH, this, true)

	private val armorDamageSetting = BooleanSetting(TranslateText.ARMOR_DAMAGE, this, false)
	private val itemSwitchSetting = BooleanSetting(TranslateText.ITEM_SWITCH, this, false)
	private val rodSetting = BooleanSetting(TranslateText.ROD, this, false)

	init {
		instance = this
	}

	fun getSmoothSneakSpeedSetting(): Float {
		return smoothSneakSpeedSetting.getValueFloat()
	}

	fun getBlockHitSetting(): BooleanSetting {
		return blockHitSetting
	}

	fun getPushingSetting(): BooleanSetting {
		return pushingSetting
	}

	fun getPushingParticleSetting(): BooleanSetting {
		return pushingParticleSetting
	}

	fun getSneakSetting(): BooleanSetting {
		return sneakSetting
	}

	fun getSmoothSneakSetting(): BooleanSetting {
		return smoothSneakSetting
	}

	fun getHealthSetting(): BooleanSetting {
		return healthSetting
	}

	fun getArmorDamageSetting(): BooleanSetting {
		return armorDamageSetting
	}

	fun getItemSwitchSetting(): BooleanSetting {
		return itemSwitchSetting
	}

	fun getRodSetting(): BooleanSetting {
		return rodSetting
	}

	companion object {
		private lateinit var instance: AnimationsMod

		@JvmStatic
		fun getInstance(): AnimationsMod {
			return instance
		}
	}
}
