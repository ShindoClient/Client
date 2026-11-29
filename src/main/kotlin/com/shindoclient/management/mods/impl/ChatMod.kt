package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class ChatMod : Mod(Icons.CHAT_SETTINGS_24, TranslateText.CHAT, TranslateText.CHAT_DESCRIPTION, ModCategory.OTHER, "betterchatting", false) {
    @JvmField val smoothSetting: BooleanSetting = BooleanSetting(TranslateText.SMOOTH, this, true)
    @JvmField val smoothSpeedSetting: NumberSetting = NumberSetting(TranslateText.SMOOTH_SPEED, this, 4.0, 1.0, 10.0, true)
    @JvmField val headSetting: BooleanSetting = BooleanSetting(TranslateText.HEAD, this, false)

    @JvmField val infinitySetting: BooleanSetting = BooleanSetting(TranslateText.INFINITY, this, false)
    @JvmField val backgroundSetting: BooleanSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)

    @JvmField val compactSetting: BooleanSetting = BooleanSetting(TranslateText.COMPACT, this, false)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: ChatMod?
    }
}
