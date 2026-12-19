package com.shindoclient.management.mods.settings.impl

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.Setting
import java.io.File


class SoundSetting: Setting {
	private var sound: File? = null

	constructor(nameTranslate: Translatable, parent: SettingOwner): super(nameTranslate, parent) {
		this.sound = null
		parent.registerSetting(this)
	}

	override fun reset() {
		this.sound = null
	}

	fun getSound(): File? {
		return sound
	}

	fun setSound(sound: File?) {
		this.sound = sound
	}
}
