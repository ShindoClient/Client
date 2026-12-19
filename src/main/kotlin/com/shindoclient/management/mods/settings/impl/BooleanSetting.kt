package com.shindoclient.management.mods.settings.impl

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.Setting


class BooleanSetting: Setting {
	private var defaultValue = false
	private var toggled: Boolean = false

	constructor(text: Translatable, parent: SettingOwner, toggled: Boolean): super(text, parent) {


		this.toggled = toggled
		this.defaultValue = toggled

		parent.registerSetting(this)
	}

	override fun reset() {
		this.toggled = defaultValue
	}

	fun isToggled(): Boolean {
		return toggled
	}

	fun setToggled(toggle: Boolean) {
		this.toggled = toggle
	}

	fun isDefaultValue(): Boolean {
		return defaultValue
	}
}
