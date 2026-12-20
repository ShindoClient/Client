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

	/**
	 * Whether ProfileManager should persist this setting as a regular mod setting.
	 * Settings backed by another system (e.g. the language) return false.
	 */
	open fun isSaved(): Boolean {
		return true
	}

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
