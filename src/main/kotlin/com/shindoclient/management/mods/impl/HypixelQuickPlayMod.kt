package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventKey
import com.shindoclient.gui.GuiQuickPlay
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import org.lwjgl.input.Keyboard

class HypixelQuickPlayMod : Mod(Icons.FAST_FORWARD_24, TranslateText.HYPIXEL_QUICK_PLAY, TranslateText.HYPIXEL_QUICK_PLAY_DESCRIPTION, ModCategory.PLAYER, "", false) {
    private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_N)

    @EventTarget fun onKey(event: EventKey) {
        if (event.getKeyCode() == keybindSetting.getKeyCode()) {
            mc.displayGuiScreen(GuiQuickPlay())
        }
    }
}
