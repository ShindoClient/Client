package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.Icons
import org.lwjgl.input.Keyboard


class InternalSettingsMod : Mod(Icons.GLIDE, TranslateText.NONE, TranslateText.NONE, ModCategory.OTHER, "", false) {
    private val modThemeSetting: ComboSetting = ComboSetting(TranslateText.HUD_THEME, this, TranslateText.NORMAL, ArrayList<Option>(listOf(
        Option(TranslateText.NORMAL), Option(TranslateText.GLOW), Option(TranslateText.OUTLINE), Option(TranslateText.VANILLA),
        Option(TranslateText.OUTLINE_GLOW), Option(TranslateText.VANILLA_GLOW), Option(TranslateText.SHADOW),
        Option(TranslateText.DARK), Option(TranslateText.LIGHT), Option(TranslateText.RECT), Option(TranslateText.MODERN),
        Option(TranslateText.TEXT), Option(TranslateText.GRADIENT_SIMPLE))))

    private val blurSetting: BooleanSetting = BooleanSetting(TranslateText.UI_BLUR, this, true)

    private val blurStrengthSetting: NumberSetting = NumberSetting(TranslateText.BLUR_STRENGTH, this, 10.0, 1.0, 20.0, false)

    private val mcFontSetting: BooleanSetting = BooleanSetting(TranslateText.MC_FONT, this, false)

    private val volumeSetting: NumberSetting = NumberSetting(TranslateText.VOLUME, this, 0.8, 0.0, 1.0, false)

    private val modMenuKeybindSetting: KeybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_RSHIFT)

    private val capeNameSetting = TextSetting(TranslateText.CUSTOM_CAPE, this, "None")

    private val clickEffectsSetting: BooleanSetting = BooleanSetting(TranslateText.CLICK_EFFECT, this, true)

    private val soundsUISetting: BooleanSetting = BooleanSetting(TranslateText.UI_SOUNDS, this, true)

    init {
        instance = this
    }

    override fun setup() {
        this.setHide(true)
        this.setToggled(true)
    }

    @EventTarget fun onKey(event: EventKey) {
        if (event.keyCode == modMenuKeybindSetting.keyCode) {
            mc.displayGuiScreen(Shindo.getInstance().getModMenu())
        }

        //		Uncomment to enable the ability to change the theme of the mod menu using the down arrow key
        //		if (events.getKeyCode() == Keyboard.KEY_DOWN) {
        //			int max = modThemeSetting.getOptions().size();
        //			int modeIndex = modThemeSetting.getOptions().indexOf(modThemeSetting.getOption());
        //
        //			if (modeIndex > 0) {
        //				modeIndex--;
        //			} else {
        //				modeIndex = max - 1;
        //			}
        //
        //			//mcFontSetting.setToggled(!mcFontSetting.isToggled());
        //
        //			modThemeSetting.setOption(modThemeSetting.getOptions().get(modeIndex));
        //
        //		}
    }

    fun getInstance(): InternalSettingsMod {
        return instance
    }

    fun getClickEffectsSetting(): BooleanSetting {
        return clickEffectsSetting
    }

    fun getSoundsUISetting(): BooleanSetting {
        return soundsUISetting
    }

    fun getVolumeSetting(): NumberSetting {
        return volumeSetting
    }

    fun getModThemeSetting(): ComboSetting {
        return modThemeSetting
    }

    fun getBlurSetting(): BooleanSetting {
        return blurSetting
    }

    fun getBlurStrengthSetting(): NumberSetting {
        return blurStrengthSetting
    }

    fun getModMenuKeybindSetting(): KeybindSetting {
        return modMenuKeybindSetting
    }

    fun getMCHUDFont(): BooleanSetting {
        return mcFontSetting
    }

    fun getCapeConfigName(): String {
        return capeNameSetting.text!!
    }

    fun setCapeConfigName(a: String) {
        capeNameSetting.text = a
    }

    companion object {
        private lateinit var instance: InternalSettingsMod

        @JvmStatic
        fun getInstance() = instance
    }
}
