package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ServerUtils

class PingDisplayMod: SimpleHUDMod(Lucide.Wifi, TranslateText.PING_DISPLAY, TranslateText.PING_DISPLAY_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		this.draw()
	}

	override fun getText(): String {
		return ServerUtils.getPing().toString() + " ms"
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.ChartNoAxesColumnIncreasing else null
	}
}
