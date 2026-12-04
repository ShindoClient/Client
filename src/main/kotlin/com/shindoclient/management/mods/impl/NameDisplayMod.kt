package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.util.*

class NameDisplayMod: SimpleHUDMod(Lucide.TAG_24, TranslateText.NAME_DISPLAY, TranslateText.NAME_DISPLAY_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	private val prefixSetting = ComboSetting(TranslateText.PREFIX, this, TranslateText.NAME, ArrayList<Option?>(Arrays.asList<Option?>(Option(TranslateText.NAME), Option(TranslateText.IGN))))

	override fun getText(): String {
		val option = prefixSetting.getOption()
		var prefix = "null"

		if (option.getTranslate() == TranslateText.NAME) {
			prefix = "Name"
		}

		if (option.getTranslate() == TranslateText.IGN) {
			prefix = "Ign"
		}

		return prefix + ": " + mc.thePlayer.gameProfile.name
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.USER else null
	}
}
