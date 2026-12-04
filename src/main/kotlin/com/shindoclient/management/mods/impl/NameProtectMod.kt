package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventText
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class NameProtectMod: Mod(Lucide.TAG_LOCK_24, TranslateText.NAME_PROTECT, TranslateText.NAME_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false) {
	private val nameSetting = TextSetting(TranslateText.NAME, this, "You")

	@EventTarget
	fun onText(event: EventText) {
		event.replace(mc.session.username, nameSetting.getText())
	}
}
