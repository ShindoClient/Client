package com.shindoclient.dsl

import com.shindoclient.addon.api.module.Category
import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.mods.ModCategory

internal fun Module.profileKey(addonId: String) = "addon.$addonId.${id()}"

internal fun Category.toModCategory() = when (this) {
	Category.PLAYER -> ModCategory.PLAYER
	Category.RENDER -> ModCategory.RENDER
	Category.HUD    -> ModCategory.HUD
	Category.WORLD  -> ModCategory.WORLD
	Category.OTHER  -> ModCategory.OTHER
}

internal fun Module.sync(enabled: Boolean, onError: (Throwable) -> Unit) {
	try {
		hostSetEnabled(enabled)
	} catch (t: Throwable) {
		onError(t)
	}
}
