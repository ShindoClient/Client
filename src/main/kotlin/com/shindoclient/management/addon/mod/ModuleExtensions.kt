package com.shindoclient.management.addon.mod

import com.shindoclient.addon.api.module.Category
import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.mods.ModCategory

/** Key of the module in profile files. */
internal fun Module.profileKey(addonId: String) = "addon.$addonId.${id()}"

internal fun Category.toModCategory() = when (this) {
	Category.PLAYER -> ModCategory.PLAYER
	Category.RENDER -> ModCategory.RENDER
	Category.HUD -> ModCategory.HUD
	Category.WORLD -> ModCategory.WORLD
	Category.OTHER -> ModCategory.OTHER
}

/** Forwards the client toggle state to the addon module, which must never crash the client. */
internal fun Module.sync(enabled: Boolean, onError: (Throwable) -> Unit) {
	try {
		hostSetEnabled(enabled)
	} catch (t: Throwable) {
		onError(t)
	}
}
