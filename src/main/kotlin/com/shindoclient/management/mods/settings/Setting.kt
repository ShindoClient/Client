package com.shindoclient.management.mods.settings

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.Mod


open class Setting {
	private var parent: Mod
	private var nameTranslate: Translatable

	constructor(nameTranslate: Translatable, parent: Mod) {
		this.nameTranslate = nameTranslate
		this.parent = parent
	}

	open fun reset() {}

	fun getParent(): Mod {
		return parent
	}

	fun getName(): String {
		return nameTranslate.getText()
	}

	fun getNameKey(): String {
		return nameTranslate.getKey()
	}
}
