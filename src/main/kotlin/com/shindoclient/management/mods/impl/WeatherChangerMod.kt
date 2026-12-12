package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide


class WeatherChangerMod: Mod(Lucide.CloudSunRain, TranslateText.WEATHER_CHANGER, TranslateText.WEATHER_CHANGER_DESCRIPTION, ModCategory.WORLD, "", false) {

	private val weatherSetting = ComboSetting(TranslateText.WEATHER, this, TranslateText.CLEAR, arrayListOf(Option(TranslateText.CLEAR), Option(TranslateText.RAIN), Option(TranslateText.STORM), Option(TranslateText.SNOW)))

	private val rainStrength = NumberSetting(TranslateText.RAIN_STRENGTH, this, 1.0, 0.0, 1.0, false)
	private val thunderStrength = NumberSetting(TranslateText.THUNDER_STRENGTH, this, 1.0, 0.0, 1.0, false)

	init {
		instance = this
	}

	fun getWeatherSetting(): ComboSetting {
		return weatherSetting
	}

	fun getRainStrength(): NumberSetting {
		return rainStrength
	}

	fun getThunderStrength(): NumberSetting {
		return thunderStrength
	}

	companion object {
		private lateinit var instance: WeatherChangerMod

		@JvmStatic
		fun getInstance(): WeatherChangerMod {
			return instance
		}
	}
}
