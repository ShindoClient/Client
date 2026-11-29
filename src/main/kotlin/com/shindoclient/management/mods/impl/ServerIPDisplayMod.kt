package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.utils.ServerUtils
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class ServerIPDisplayMod : SimpleHUDMod(Icons.WIFI_1_24, TranslateText.SERVER_IP, TranslateText.SERVER_IP_DISPLAY_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    override fun getText(): String? {
        return ServerUtils.getServerIP()
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.SERVER else null
    }
}
