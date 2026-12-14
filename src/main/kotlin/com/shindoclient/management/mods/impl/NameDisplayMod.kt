package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide

class NameDisplayMod: SimpleHUDMod(Lucide.Tag, TranslateText.NAME_DISPLAY, TranslateText.NAME_DISPLAY_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	private val prefixSetting = ComboSetting(TranslateText.PREFIX, this, TranslateText.NAME, arrayListOf(Option(TranslateText.NAME), Option(TranslateText.IGN)))

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		this.draw()
	}

	override fun getText(): String {
		val option = prefixSetting.getOption()
		var prefix = "null"

		if (option.getTranslate() == TranslateText.NAME) {
			prefix = "Name"
		}

		if (option.getTranslate() == TranslateText.IGN) {
			prefix = "Ign"
		}

		val name = if (mc.thePlayer != null) mc.thePlayer.gameProfile.name else "Player"
		return "$prefix: $name"
	}
	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.User else null
	}
}
