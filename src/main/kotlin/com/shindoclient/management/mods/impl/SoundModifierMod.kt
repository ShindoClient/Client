package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventPlaySound
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod

class SoundModifierMod : Mod(Icons.HEADPHONES_SOUND_WAVE_24, TranslateText.SOUND_MODIFIER, TranslateText.SOUND_MODIFIER_DESCRIPTION, ModCategory.OTHER, "", false) {
    private val noteSetting = NumberSetting(TranslateText.NOTE, this, 100.0, 0.0, 100.0, true)
    private val tntSetting = NumberSetting(TranslateText.TNT, this, 100.0, 0.0, 100.0, true)
    private val portalSetting = NumberSetting(TranslateText.PORTAL, this, 100.0, 0.0, 100.0, true)
    private val stepSetting = NumberSetting(TranslateText.STEP, this, 100.0, 0.0, 100.0, true)
    private val mobsSetting = NumberSetting(TranslateText.MOBS, this, 100.0, 0.0, 100.0, true)
    private val recordsSetting = NumberSetting(TranslateText.RECORDS, this, 100.0, 0.0, 100.0, true)
    private val fireworksSetting = NumberSetting(TranslateText.FIREWORKS, this, 100.0, 0.0, 100.0, true)

    @EventTarget fun onPlaySound(event: EventPlaySound) {
        if (event.getSoundName().startsWith("fireworks")) {
            event.setVolume(fireworksSetting.getValueInt() / 100f)
        }

        if (event.getSoundName().startsWith("records")) {
            event.setVolume(recordsSetting.getValueInt() / 100f)
        }

        if (event.getSoundName().startsWith("step")) {
            event.setVolume(stepSetting.getValueInt() / 100f)
        }

        if (event.getSoundName().contains("mob")) {
            event.setVolume(mobsSetting.getValueInt() / 100f)
        }

        if (event.getSoundName().startsWith("note")) {
            event.setVolume(noteSetting.getValueInt() / 100f)
        }

        if (event.getSoundName() == "game.tnt.primed" || event.getSoundName() == "random.explode" || event.getSoundName() == "creeper.primed") {
            event.setVolume(tntSetting.getValueInt() / 100f)
        }

        if (event.getSoundName().startsWith("portal")) {
            event.setVolume(portalSetting.getValueInt() / 100f)
        }
    }
}
