package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.utils.PlayerUtils
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.potion.Potion

class PotionCounterMod : SimpleHUDMod(Icons.BEAKER_OFF_20, TranslateText.POTION_COUNTER, TranslateText.POTION_COUNTER_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    override fun getText(): String {
        val amount = PlayerUtils.getPotionsFromInventory(Potion.heal)

        return amount.toString() + " " + (if (amount <= 1) "pot" else "pots")
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.ARCHIVE else null
    }
}
