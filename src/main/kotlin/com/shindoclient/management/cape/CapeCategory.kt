package com.shindoclient.management.cape

import com.shindoclient.animation.ColorAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText

enum class CapeCategory {
	ALL(TranslateText.ALL.getText()), MINECON("Minecon"), FLAG("Flags"), SOAR("Soar"), CARTOON("Cartoon"), MISC("Misc"), CUSTOM("Custom");

	private val tName: String
	private val backgroundAnimation = SimpleAnimation()
	private val textColorAnimation = ColorAnimation()

	constructor(name: String) {
		this.tName = name
	}

	fun getName(): String {
		return tName
	}

	fun getBackgroundAnimation(): SimpleAnimation {
		return backgroundAnimation
	}

	fun getTextColorAnimation(): ColorAnimation {
		return textColorAnimation
	}
}
