package com.shindoclient.management.addon.mod

import com.shindoclient.addon.api.module.HudModule
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.addon.mod.setting.AddonSettingBinder
import com.shindoclient.management.addon.text.AddonText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.nanovg.font.lucide.Lucide

/** Shows an addon HUD module as a draggable client HUD element. */
class AddonHudMod(addonId: String, private val module: HudModule, private val onError: (Throwable) -> Unit) : HUDMod(
	Lucide.Puzzle,
	AddonText(module.profileKey(addonId), module.name()),
	AddonText(module.profileKey(addonId) + ".description", module.description()),
	addonId,
	false,
) {
	private val canvas = AddonHudCanvas(this)
	private var failures = 0

	init {
		AddonSettingBinder.bind(this, module.profileKey(addonId), module)
	}

	override fun onEnable() {
		failures = 0
		super.onEnable()
		if (isToggled()) module.sync(true, onError)
	}

	override fun onDisable() {
		super.onDisable()
		module.sync(false, onError)
	}

	@EventTarget
	fun onRender(event: EventNVG) {
		if (!module.isEnabled || failures >= MAX_FAILURES) return
		try {
			module.render(canvas, event.partialTicks)
			failures = 0
		} catch (t: Throwable) {
			// Rendering runs every frame: stop drawing instead of flooding the log
			if (++failures >= MAX_FAILURES) onError(t)
		}
	}

	private companion object {
		const val MAX_FAILURES = 10
	}
}
