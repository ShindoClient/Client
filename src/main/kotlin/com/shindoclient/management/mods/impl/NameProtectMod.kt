package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventText
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod

class NameProtectMod : Mod(Icons.TAG_LOCK_24, TranslateText.NAME_PROTECT, TranslateText.NAME_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false) {
    private val nameSetting = TextSetting(TranslateText.NAME, this, "You")

    @EventTarget fun onText(event: EventText) {
        event.replace(mc.getSession().getUsername(), nameSetting.getText())
    }
}
