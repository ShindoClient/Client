package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.util.ArrayList
import java.util.Arrays

class WeatherChangerMod : Mod(Icons.WEATHER_MOON_OFF_24, TranslateText.WEATHER_CHANGER, TranslateText.WEATHER_CHANGER_DESCRIPTION, ModCategory.WORLD, "", false) {
    @JvmField val weatherSetting: ComboSetting = ComboSetting(TranslateText.WEATHER, this, TranslateText.CLEAR, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.CLEAR), Option(TranslateText.RAIN), Option(TranslateText.STORM), Option(TranslateText.SNOW))))

    @JvmField val rainStrength: NumberSetting = NumberSetting(TranslateText.RAIN_STRENGTH, this, 1.0, 0.0, 1.0, false)
    @JvmField val thunderStrength: NumberSetting = NumberSetting(TranslateText.THUNDER_STRENGTH, this, 1.0, 0.0, 1.0, false)

    init {
        instance = this
    }

    companion object {
        @JvmField val instance: WeatherChangerMod?
    }
}
