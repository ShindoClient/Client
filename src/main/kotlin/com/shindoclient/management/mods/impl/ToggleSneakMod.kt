package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.gui.Gui
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.client.settings.KeyBinding

class ToggleSneakMod : Mod(Icons.KEYBOARD_SHIFT_24, TranslateText.TOGGLE_SNEAK, TranslateText.TOGGLE_SNEAK_DESCRIPTION, ModCategory.PLAYER, "sprint", false) {
    private var toggle = false

    override fun setup() {
        toggle = false
    }

    @EventTarget fun onKey(event: EventKey) {
        if (event.getKeyCode() == mc.gameSettings.keyBindSneak.getKeyCode()) {
            toggle = !toggle
        }
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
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
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), state)
    }
}
