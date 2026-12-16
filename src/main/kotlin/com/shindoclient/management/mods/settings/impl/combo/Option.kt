package com.shindoclient.management.mods.settings.impl.combo

import com.shindoclient.management.language.Translatable


class Option {
	private val nameTranslate: Translatable

	constructor(nameTranslate: Translatable) {
		this.nameTranslate = nameTranslate
	}

	fun getName(): String {
		return nameTranslate.getText()
	}

	fun getNameKey(): String {
		return nameTranslate.getKey()
	}

	fun getTranslate(): Translatable {
		return nameTranslate
	}
}
