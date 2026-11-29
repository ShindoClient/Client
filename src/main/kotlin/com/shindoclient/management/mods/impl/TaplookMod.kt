package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.combo.Option
import org.lwjgl.input.Keyboard
import java.util.ArrayList
import java.util.Arrays

class TaplookMod : Mod(Icons.TAP_SINGLE_24, TranslateText.TAPLOOK, TranslateText.TAPLOOK_DESCRIPTION, ModCategory.PLAYER, "", false) {
    private var active = false
    private var prevPerspective = 0

    private val modeSetting = ComboSetting(TranslateText.PERSPECTIVE, this, TranslateText.FRONT, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.FRONT), Option(TranslateText.BEHIND))))

    private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_P)

    @EventTarget fun onTick(event: EventTick?) {
        if (keybindSetting.isKeyDown()) {
            if (!active) {
                this.start()
            }
        } else if (active) {
            this.stop()
        }
    }

    private fun start() {
        val option = modeSetting.getOption()
        val perspective = if (option.getTranslate() == TranslateText.FRONT) 2 else 1

        active = true
        prevPerspective = mc.gameSettings.thirdPersonView
        mc.gameSettings.thirdPersonView = perspective
        mc.renderGlobal.setDisplayListEntitiesDirty()
    }

    private fun stop() {
        active = false
        mc.gameSettings.thirdPersonView = prevPerspective
        mc.renderGlobal.setDisplayListEntitiesDirty()
    }
}
