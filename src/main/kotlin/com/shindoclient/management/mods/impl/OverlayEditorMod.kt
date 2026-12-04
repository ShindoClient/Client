package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventFireOverlay
import com.shindoclient.events.impl.EventRenderPumpkinOverlay
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class OverlayEditorMod: Mod(Lucide.PROHIBITED_MULTIPLE_24, TranslateText.OVERLAY_EDITOR, TranslateText.OVERLAY_EDITOR_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val hidePumpkinSetting = BooleanSetting(TranslateText.HIDE_PUMPKIN, this, false)
	private val hideFireSetting = BooleanSetting(TranslateText.HIDE_FIRE, this, false)

	@EventTarget
	fun onRenderPumpkinOverlay(event: EventRenderPumpkinOverlay) {
		event.isCancelled = hidePumpkinSetting.isToggled()
	}

	@EventTarget
	fun onFireOverlay(event: EventFireOverlay) {
		event.isCancelled = hideFireSetting.isToggled()
	}
}
