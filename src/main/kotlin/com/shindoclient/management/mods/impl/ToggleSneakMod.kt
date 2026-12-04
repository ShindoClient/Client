package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.gui.Gui
import net.minecraft.client.settings.KeyBinding

class ToggleSneakMod: Mod(Lucide.KEYBOARD_SHIFT_24, TranslateText.TOGGLE_SNEAK, TranslateText.TOGGLE_SNEAK_DESCRIPTION, ModCategory.PLAYER, "sprint", false) {
	private var toggle = false

	override fun setup() {
		toggle = false
	}

	@EventTarget
	fun onKey(event: EventKey) {
		if (event.keyCode == mc.gameSettings.keyBindSneak.keyCode) {
			toggle = !toggle
		}
	}

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		if (mc.currentScreen is Gui) {
			setSneak(false)
		} else {
			setSneak(toggle)
		}
	}

	override fun onDisable() {
		super.onDisable()
		toggle = false
		setSneak(false)
	}

	private fun setSneak(state: Boolean) {
		KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.keyCode, state)
	}
}
