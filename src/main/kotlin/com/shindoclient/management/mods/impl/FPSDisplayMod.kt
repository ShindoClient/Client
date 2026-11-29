package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import net.minecraft.client.Minecraft
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class FPSDisplayMod : SimpleHUDMod(Icons.FPS_30_24, TranslateText.FPS_DISPLAY, TranslateText.FPS_DISPLAY_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    override fun getText(): String {
        return Minecraft.getDebugFPS().toString() + " FPS"
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.MONITOR else null
    }
}
