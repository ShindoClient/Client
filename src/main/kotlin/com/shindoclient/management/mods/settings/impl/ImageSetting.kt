package com.shindoclient.management.mods.settings.impl

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.Setting
import java.io.File


class ImageSetting: Setting {

	private var image: File? = null

	constructor(nameTranslate: Translatable, parent: SettingOwner): super(nameTranslate, parent) {
		this.image = null
		parent.registerSetting(this)
	}

	override fun reset() {
		this.image = null
	}

	fun getImage(): File? {
		return image
	}

	fun setImage(image: File?) {
		this.image = image
	}
}
