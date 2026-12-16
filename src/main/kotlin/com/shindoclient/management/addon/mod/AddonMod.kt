package com.shindoclient.management.addon.mod

import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.addon.mod.setting.AddonSettingBinder
import com.shindoclient.management.addon.text.AddonText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.nanovg.font.lucide.Lucide

/** Shows an addon module in the mod menu. */
class AddonMod(addonId: String, private val module: Module, private val onError: (Throwable) -> Unit) : Mod(
	Lucide.Puzzle,
	AddonText(module.profileKey(addonId), module.name()),
	AddonText(module.profileKey(addonId) + ".description", module.description()),
	module.category().toModCategory(),
	addonId,
	false,
) {
	init {
		AddonSettingBinder.bind(this, module.profileKey(addonId), module)
	}

	override fun onEnable() {
		super.onEnable()
		// super may have switched the mod off again because of the server blacklist
		if (isToggled()) module.sync(true, onError)
	}

	override fun onDisable() {
		super.onDisable()
		module.sync(false, onError)
	}
}
