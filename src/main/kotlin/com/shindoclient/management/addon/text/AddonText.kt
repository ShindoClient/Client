package com.shindoclient.management.addon.text

import com.shindoclient.management.language.Translatable

/** A label provided by an addon. It has its own key so profiles never collide with client mods. */
class AddonText(private val textKey: String, private val value: String) : Translatable {
	override fun getText() = value
	override fun getKey() = textKey
}
