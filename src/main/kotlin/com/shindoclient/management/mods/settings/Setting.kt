package com.shindoclient.management.mods.settings

import com.shindoclient.management.language.Translatable


open class Setting {
	private var parent: SettingOwner
	private var nameTranslate: Translatable

	constructor(nameTranslate: Translatable, parent: SettingOwner) {
		this.nameTranslate = nameTranslate
		this.parent = parent
	}

	open fun reset() {}

	fun getParent(): SettingOwner {
		return parent
	}

	fun getName(): String {
		return nameTranslate.getText()
	}

	fun getNameKey(): String {
		return nameTranslate.getKey()
	}
}
