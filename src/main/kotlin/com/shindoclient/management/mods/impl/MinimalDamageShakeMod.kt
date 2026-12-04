package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventHurtCamera
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class MinimalDamageShakeMod: Mod(Lucide.PHONE_SHAKE_24, TranslateText.MINIMAL_DAMAGE_SHAKE, TranslateText.MINIMAL_DAMAGE_SHAKE_DESCRIPTION, ModCategory.RENDER, "nohurtcam", false) {
	private val intensitySetting = NumberSetting(TranslateText.INTENSITY, this, 0.0, 0.0, 100.0, true)

	@EventTarget
	fun onHurtCamera(event: EventHurtCamera) {
		event.intensity = intensitySetting.getValueFloat() / 100f
	}
}
