package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.impl.EventAttackEntity
import com.shindoclient.events.impl.EventDamageEntity
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class ComboCounterMod : SimpleHUDMod(Icons.SHIFTS_30_MINUTES_24, TranslateText.COMBO_COUNTER, TranslateText.COMBO_COUNTER_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    private var hitTime: Long = -1
    private var combo = 0
    private var possibleTarget = 0

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    @EventTarget fun onTick(event: EventTick?) {
        if ((System.currentTimeMillis() - hitTime) > 2000) {
            combo = 0
        }
    }

    @EventTarget fun onAttackEntity(event: EventAttackEntity) {
        possibleTarget = event.getEntity().getEntityId()
    }

    @EventTarget fun onDamageEntity(event: EventDamageEntity) {
        if (event.getEntity().getEntityId() == possibleTarget) {
            combo++
            possibleTarget = -1
            hitTime = System.currentTimeMillis()
        } else if (event.getEntity() === mc.thePlayer) {
            combo = 0
        }
    }

    override fun getText(): String {
        if (combo == 0) {
            return "No Combo"
        } else {
            return combo.toString() + " Combo"
        }
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.BAR_CHERT else null
    }
}
