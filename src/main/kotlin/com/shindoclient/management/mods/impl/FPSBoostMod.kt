package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.ServerUtils
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class FPSBoostMod : Mod(Icons.FPS_960_24, TranslateText.FPS_BOOST, TranslateText.FPS_BOOST_DESCRIPTION, ModCategory.OTHER, "framespatcherperformance", false) {
    @JvmField val chunkDelaySetting: BooleanSetting = BooleanSetting(TranslateText.CHUNK_DELAY, this, false)
    @JvmField val delaySetting: NumberSetting = NumberSetting(TranslateText.DELAY, this, 5.0, 1.0, 12.0, true)
    private val removeBotSetting = BooleanSetting(TranslateText.REMOVE_BOT, this, false)

    init {
        instance = this
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
        if (removeBotSetting.isToggled()) {
            for (entity in mc.theWorld.loadedEntityList) {
                if (entity.isInvisible() && !ServerUtils.isInTablist(entity)) {
                    mc.theWorld.removeEntity(entity)
                }
            }
        }
    }

    companion object {
        @JvmField val instance: FPSBoostMod?
    }
}
