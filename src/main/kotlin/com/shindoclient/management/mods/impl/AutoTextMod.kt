package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import org.lwjgl.input.Keyboard

class AutoTextMod : Mod(Icons.TEXT_ADD_T_24, TranslateText.AUTO_TEXT, TranslateText.AUTO_TEXT_DESCRIPTION, ModCategory.PLAYER, "messagetexthotkeymacro", false) {
    private val text1KeybindSetting = KeybindSetting(TranslateText.TEXT_1_KEY, this, Keyboard.KEY_NONE)
    private val text1Setting = TextSetting(TranslateText.TEXT_1, this, "")
    private val text2KeybindSetting = KeybindSetting(TranslateText.TEXT_2_KEY, this, Keyboard.KEY_NONE)
    private val text2Setting = TextSetting(TranslateText.TEXT_2, this, "")
    private val text3KeybindSetting = KeybindSetting(TranslateText.TEXT_3_KEY, this, Keyboard.KEY_NONE)
    private val text3Setting = TextSetting(TranslateText.TEXT_3, this, "")

    @EventTarget fun onKey(event: EventKey) {
        if (event.getKeyCode() == text1KeybindSetting.getKeyCode()) {
            mc.thePlayer.sendChatMessage(text1Setting.getText())
        }

        if (event.getKeyCode() == text2KeybindSetting.getKeyCode()) {
            mc.thePlayer.sendChatMessage(text2Setting.getText())
        }

        if (event.getKeyCode() == text3KeybindSetting.getKeyCode()) {
            mc.thePlayer.sendChatMessage(text3Setting.getText())
        }
    }
}
