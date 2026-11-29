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

class WaveyCapesMod : Mod(Icons.STREAM_24, TranslateText.WAVEY_CAPES, TranslateText.WAVEY_CAPES_DESCRIPTION, ModCategory.RENDER, "clothcapesoftfabriccloak", false) {
    val gravitySetting: NumberSetting = NumberSetting(TranslateText.GRAVITY, this, 15.0, 2.0, 30.0, false)
    val movementSetting: ComboSetting = ComboSetting(TranslateText.MOVEMENT, this, TranslateText.BASIC, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.VANILLA), Option(TranslateText.BASIC))))

    val styleSetting: ComboSetting = ComboSetting(TranslateText.STYLE, this, TranslateText.SMOOTH, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.BLOCKY), Option(TranslateText.SMOOTH))))

    val modeSetting: ComboSetting = ComboSetting(TranslateText.MODE, this, TranslateText.WAVES, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.NONE), Option(TranslateText.WAVES))))

    @JvmField val heightMultiplierSetting: NumberSetting = NumberSetting(TranslateText.HEIGHT_MULTIPLIER, this, 6.0, 2.0, 10.0, true)

    init {
        instance = this
    }

    override fun onEnable() {
        super.onEnable()

        if (MoBendsMod.Companion.getInstance().isToggled()) {
            MoBendsMod.Companion.getInstance().setToggled(false)
        }
    }

    companion object {
        @JvmField val instance: WaveyCapesMod?
    }
}
