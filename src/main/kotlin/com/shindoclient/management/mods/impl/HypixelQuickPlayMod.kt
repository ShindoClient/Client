package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.gui.GuiQuickPlay
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import org.lwjgl.input.Keyboard

class HypixelQuickPlayMod: Mod(Lucide.FAST_FORWARD_24, TranslateText.HYPIXEL_QUICK_PLAY, TranslateText.HYPIXEL_QUICK_PLAY_DESCRIPTION, ModCategory.PLAYER, "", false) {
	private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_N)

	@EventTarget
	fun onKey(event: EventKey) {
		if (event.keyCode == keybindSetting.getKeyCode()) {
			mc.displayGuiScreen(GuiQuickPlay())
		}
	}
}
