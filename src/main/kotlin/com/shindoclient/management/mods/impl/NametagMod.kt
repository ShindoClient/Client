package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class NametagMod: Mod(Lucide.TAG_QUESTION_MARK_24, TranslateText.NAMETAG, TranslateText.NAMETAG_DESCRIPTION, ModCategory.PLAYER, "", false) {
	init {
		instance = this
	}

	companion object {
		@JvmField val instance: NametagMod?
	}
}
