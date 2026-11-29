package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class PlayTimeDisplayMod : SimpleHUDMod(Icons.ACCESS_TIME_24, TranslateText.PLAY_TIME_DISPLAY, TranslateText.PLAY_TIME_DISPLAY_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    override fun getText(): String {
        var sec = ((System.currentTimeMillis() - Shindo.Companion.getInstance().getLaunchTime()) / 1000).toInt()
        val min = (sec % 3600) / 60
        val hour = sec / 3600
        sec = sec % 60

        return String.format("%02d", hour) + ":" + String.format("%02d", min) + ":" + String.format("%02d", sec)
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.CLOCK else null
    }
}
