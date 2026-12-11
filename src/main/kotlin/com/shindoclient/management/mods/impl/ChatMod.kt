package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class ChatMod: Mod(Lucide.MessageSquareMore, TranslateText.CHAT, TranslateText.CHAT_DESCRIPTION, ModCategory.OTHER, "betterchatting", false) {

	private val smoothSetting = BooleanSetting(TranslateText.SMOOTH, this, true)
	private val smoothSpeedSetting = NumberSetting(TranslateText.SMOOTH_SPEED, this, 4.0, 1.0, 10.0, true)
	private val headSetting = BooleanSetting(TranslateText.HEAD, this, false)

	private val infinitySetting = BooleanSetting(TranslateText.INFINITY, this, false)
	private val backgroundSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)

	private val compactSetting = BooleanSetting(TranslateText.COMPACT, this, false)

	init {
		instance = this
	}

	fun getSmoothSetting(): BooleanSetting {
		return smoothSetting
	}

	fun getSmoothSpeedSetting(): NumberSetting {
		return smoothSpeedSetting
	}

	fun getHeadSetting(): BooleanSetting {
		return headSetting
	}

	fun getInfinitySetting(): BooleanSetting {
		return infinitySetting
	}

	fun getBackgroundSetting(): BooleanSetting {
		return backgroundSetting
	}

	fun getCompactSetting(): BooleanSetting {
		return compactSetting
	}

	companion object {
		private lateinit var instance: ChatMod

		fun getInstance(): ChatMod {
			return instance
		}
	}
}
