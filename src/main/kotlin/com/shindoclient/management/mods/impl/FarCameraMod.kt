package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventCameraRotation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class FarCameraMod: Mod(Lucide.MEET_NOW_24, TranslateText.FAR_CAMERA, TranslateText.FAR_CAMERA_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val rangeSetting = NumberSetting(TranslateText.RANGE, this, 15.0, 0.0, 50.0, true)

	@EventTarget
	fun onCameraRotation(event: EventCameraRotation) {
		event.thirdPersonDistance = rangeSetting.getValueFloat()
	}
}
