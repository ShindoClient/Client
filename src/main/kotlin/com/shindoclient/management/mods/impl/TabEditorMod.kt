package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class TabEditorMod: Mod(Lucide.GridLinesHorizontal, TranslateText.TAB_EDITOR, TranslateText.TAB_EDITOR_DESCRIPTION, ModCategory.RENDER, "", false) {

	private val backgroundSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)
	private val headSetting = BooleanSetting(TranslateText.HEAD, this, true)

	init {
		instance = this
	}

	fun getBackgroundSetting(): BooleanSetting {
		return backgroundSetting
	}

	fun getHeadSetting(): BooleanSetting {
		return headSetting
	}

	companion object {
		private lateinit var instance: TabEditorMod

		@JvmStatic
		fun getInstance(): TabEditorMod {
			return instance
		}
	}
}
