package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventPlaySound
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide

class SoundModifierMod: Mod(Lucide.HEADPHONES_SOUND_WAVE_24, TranslateText.SOUND_MODIFIER, TranslateText.SOUND_MODIFIER_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val noteSetting = NumberSetting(TranslateText.NOTE, this, 100.0, 0.0, 100.0, true)
	private val tntSetting = NumberSetting(TranslateText.TNT, this, 100.0, 0.0, 100.0, true)
	private val portalSetting = NumberSetting(TranslateText.PORTAL, this, 100.0, 0.0, 100.0, true)
	private val stepSetting = NumberSetting(TranslateText.STEP, this, 100.0, 0.0, 100.0, true)
	private val mobsSetting = NumberSetting(TranslateText.MOBS, this, 100.0, 0.0, 100.0, true)
	private val recordsSetting = NumberSetting(TranslateText.RECORDS, this, 100.0, 0.0, 100.0, true)
	private val fireworksSetting = NumberSetting(TranslateText.FIREWORKS, this, 100.0, 0.0, 100.0, true)

	@EventTarget
	fun onPlaySound(event: EventPlaySound) {
		if (event.soundName.startsWith("fireworks")) {
			event.volume = fireworksSetting.getValueInt() / 100f
		}

		if (event.soundName.startsWith("records")) {
			event.volume = recordsSetting.getValueInt() / 100f
		}

		if (event.soundName.startsWith("step")) {
			event.volume = stepSetting.getValueInt() / 100f
		}

		if (event.soundName.contains("mob")) {
			event.volume = mobsSetting.getValueInt() / 100f
		}

		if (event.soundName.startsWith("note")) {
			event.volume = noteSetting.getValueInt() / 100f
		}

		if (event.soundName == "game.tnt.primed" || event.soundName == "random.explode" || event.soundName == "creeper.primed") {
			event.volume = tntSetting.getValueInt() / 100f
		}

		if (event.soundName.startsWith("portal")) {
			event.volume = portalSetting.getValueInt() / 100f
		}
	}
}
