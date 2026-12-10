package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventClickMouse
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import org.lwjgl.input.Mouse


@Suppress("BoxCollection")
class CPSDisplayMod: SimpleHUDMod(Lucide.Mouse, TranslateText.CPS_DISPLAY, TranslateText.CPS_DISPLAY_DESCRIPTION, "", false) {
	private val leftPresses = mutableListOf<Long>()
	private val rightPresses = mutableListOf<Long>()

	private val rightClickSetting = BooleanSetting(TranslateText.RIGHT_CLICK, this, true)
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun EventNVG.onRender2D() {
		draw()
	}

	@EventTarget
	fun EventClickMouse.onClickMouse() {
		if (Mouse.getEventButtonState()) {
			if (this.button == 0) {
				leftPresses.add(System.currentTimeMillis())
			}

			if (this.button == 1) {
				rightPresses.add(System.currentTimeMillis())
			}
		}
	}

	@EventTarget
	fun EventTick.onTick() {
		leftPresses.removeIf { t: Long? -> System.currentTimeMillis() - t!! > 1000 }
		rightPresses.removeIf { t: Long? -> System.currentTimeMillis() - t!! > 1000 }
	}

	override fun getText(): String {
		return (if (rightClickSetting.isToggled()) leftPresses.size.toString() + " | " + rightPresses.size else leftPresses.size).toString() + " CPS"
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.MousePointer2 else null
	}
}
