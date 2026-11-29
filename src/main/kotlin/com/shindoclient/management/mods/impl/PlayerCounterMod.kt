package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class PlayerCounterMod : SimpleHUDMod(Icons.PERSON_ADD_24, TranslateText.PLAYER_COUNTER, TranslateText.PLAYER_COUNTER_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    override fun getText(): String {
        return "Player: " + mc.thePlayer.sendQueue.getPlayerInfoMap().size
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.USERS else null
    }
}
