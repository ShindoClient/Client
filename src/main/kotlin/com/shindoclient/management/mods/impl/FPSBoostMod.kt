package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ServerUtils


class FPSBoostMod: Mod(Lucide.CircleGauge, TranslateText.FPS_BOOST, TranslateText.FPS_BOOST_DESCRIPTION, ModCategory.OTHER, "framespatcherperformance", false) {
	private val chunkDelaySetting = BooleanSetting(TranslateText.CHUNK_DELAY, this, false)
	private val delaySetting = NumberSetting(TranslateText.DELAY, this, 5.0, 1.0, 12.0, true)
	private val removeBotSetting = BooleanSetting(TranslateText.REMOVE_BOT, this, false)

	init {
		instance = this
	}

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		if (removeBotSetting.isToggled()) {
			for (entity in mc.theWorld.loadedEntityList) {
				if (entity.isInvisible && !ServerUtils.isInTablist(entity)) {
					mc.theWorld.removeEntity(entity)
				}
			}
		}
	}

	fun getChunkDelaySetting(): BooleanSetting {
		return chunkDelaySetting
	}

	fun getDelaySetting(): NumberSetting {
		return delaySetting
	}

	companion object {
		private var instance: FPSBoostMod? = null

		@JvmStatic
		fun getInstance(): FPSBoostMod? {
			return instance
		}
	}
}
