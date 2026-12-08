package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide


class WaveyCapesMod: Mod(Lucide.WavesHorizontal, TranslateText.WAVEY_CAPES, TranslateText.WAVEY_CAPES_DESCRIPTION, ModCategory.RENDER, "clothcapesoftfabriccloak", false) {
	private val gravitySetting = NumberSetting(TranslateText.GRAVITY, this, 15.0, 2.0, 30.0, false)
	private val movementSetting = ComboSetting(TranslateText.MOVEMENT, this, TranslateText.BASIC, ArrayList(listOf(Option(TranslateText.VANILLA), Option(TranslateText.BASIC))))
	private val styleSetting = ComboSetting(TranslateText.STYLE, this, TranslateText.SMOOTH, ArrayList(listOf(Option(TranslateText.BLOCKY), Option(TranslateText.SMOOTH))))
	private val modeSetting = ComboSetting(TranslateText.MODE, this, TranslateText.WAVES, ArrayList(listOf(Option(TranslateText.NONE), Option(TranslateText.WAVES))))
	private val heightMultiplierSetting = NumberSetting(TranslateText.HEIGHT_MULTIPLIER, this, 6.0, 2.0, 10.0, true)

	init {
		instance = this
	}

	override fun onEnable() {
		super.onEnable()

		if (MoBendsMod.getInstance().isToggled()) {
			MoBendsMod.getInstance().setToggled(false)
		}
	}

	companion object {
		private lateinit var instance: WaveyCapesMod

		@JvmStatic
		fun getInstance(): WaveyCapesMod {
			return instance
		}
	}

	fun getGravitySetting(): NumberSetting {
		return gravitySetting
	}

	fun getMovementSetting(): ComboSetting {
		return movementSetting
	}

	fun getStyleSetting(): ComboSetting {
		return styleSetting
	}

	fun getModeSetting(): ComboSetting {
		return modeSetting
	}

	fun getHeightMultiplierSetting(): NumberSetting {
		return heightMultiplierSetting
	}
}
