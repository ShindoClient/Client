package com.shindoclient.management.mods.settings.impl

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.Setting


class TextSetting: Setting {
	private var defaultText: String
	private var text: String

	constructor(tText: Translatable, parent: SettingOwner, text: String): super(tText, parent) {

		this.text = text
		this.defaultText = text

		parent.registerSetting(this)
	}

	override fun reset() {
		this.text = defaultText
	}

	fun getText(): String {
		return text
	}

	fun setText(text: String) {
		this.text = text
	}

	fun getDefaultText(): String {
		return defaultText
	}
}
