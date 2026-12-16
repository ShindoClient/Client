package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting


class BooleanSetting: Setting {
	private var defaultValue = false
	private var toggled: Boolean = false

	constructor(text: Translatable, parent: Mod, toggled: Boolean): super(text, parent) {


		this.toggled = toggled
		this.defaultValue = toggled

		Shindo.getInstance().getModManager().addSettings(this)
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
