package com.shindoclient.management.addon.text

import com.shindoclient.management.language.Translatable

class AddonText(private val textKey: String, private val value: String) : Translatable {
	override fun getText() = value
	override fun getKey() = textKey
}
