package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.Minecraft

class FPSDisplayMod: SimpleHUDMod(Lucide.FPS_30_24, TranslateText.FPS_DISPLAY, TranslateText.FPS_DISPLAY_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		this.draw()
	}

	override fun getText(): String {
		return Minecraft.getDebugFPS().toString() + " FPS"
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.MONITOR else null
	}
}
