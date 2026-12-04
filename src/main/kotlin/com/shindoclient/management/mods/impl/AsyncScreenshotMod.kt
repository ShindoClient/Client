package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class AsyncScreenshotMod: Mod(Lucide.SCREENSHOT_24, TranslateText.ASYNC_SCREENSHOT, TranslateText.ASYNC_SCREENSHOT_DESCRIPTION, ModCategory.OTHER, "patcher", false) {
	val messageSetting: BooleanSetting = BooleanSetting(TranslateText.MESSAGE, this, true)
	val clipboardSetting: BooleanSetting = BooleanSetting(TranslateText.CLIPBOARD, this, false)

	init {
		instance = this
	}

	companion object {
		@JvmField val instance: AsyncScreenshotMod?
	}
}
