package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class DayCounterMod: SimpleHUDMod(Lucide.CalendarClock, TranslateText.DAY_COUNTER, TranslateText.DAY_COUNTER_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun EventNVG.onRender2D() {
		draw()
	}

	override fun getText(): String {
		val time = mc.theWorld.getWorldInfo().worldTotalTime / 24000L

		return time.toString() + " Day" + (if (time != 1L) "s" else "")
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.Sunrise else null
	}
}
