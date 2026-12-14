package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class AsyncScreenshotMod: Mod(Lucide.Camera, TranslateText.ASYNC_SCREENSHOT, TranslateText.ASYNC_SCREENSHOT_DESCRIPTION, ModCategory.OTHER, "patcher", false) {
	private val messageSetting = BooleanSetting(TranslateText.MESSAGE, this, true)
	private val clipboardSetting = BooleanSetting(TranslateText.CLIPBOARD, this, false)

	init {
		instance = this
	}

	fun getMessageSetting(): BooleanSetting {
		return messageSetting
	}

	fun getClipboardSetting(): BooleanSetting {
		return clipboardSetting
	}

	companion object {
		private lateinit var instance: AsyncScreenshotMod

		@JvmStatic
		fun getInstance(): AsyncScreenshotMod {
			return instance
		}
	}
}
