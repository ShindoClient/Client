package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.management.language.Language
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.Lucide
import org.lwjgl.input.Keyboard


class InternalSettingsMod: Mod(Lucide.Package, TranslateText.NONE, TranslateText.NONE, ModCategory.OTHER, "", false) {
	private val modThemeSetting: ComboSetting = ComboSetting(TranslateText.HUD_THEME, this, TranslateText.NORMAL, arrayListOf(Option(TranslateText.NORMAL), Option(TranslateText.GLOW), Option(TranslateText.OUTLINE), Option(TranslateText.VANILLA), Option(TranslateText.OUTLINE_GLOW), Option(TranslateText.VANILLA_GLOW), Option(TranslateText.SHADOW), Option(TranslateText.DARK), Option(TranslateText.LIGHT), Option(TranslateText.RECT), Option(TranslateText.MODERN), Option(TranslateText.TEXT), Option(TranslateText.GRADIENT_SIMPLE)))
	private val modLayoutSetting: ComboSetting = ComboSetting(TranslateText.MOD_LAYOUT, this, TranslateText.LAYOUT_LIST, arrayListOf(Option(TranslateText.LAYOUT_LIST), Option(TranslateText.LAYOUT_GRID)))
	private val blurSetting: BooleanSetting = BooleanSetting(TranslateText.UI_BLUR, this, true)
	private val blurStrengthSetting: NumberSetting = NumberSetting(TranslateText.BLUR_STRENGTH, this, 10.0, 1.0, 20.0, false)
	private val mcFontSetting: BooleanSetting = BooleanSetting(TranslateText.MC_FONT, this, false)
	private val volumeSetting: NumberSetting = NumberSetting(TranslateText.VOLUME, this, 0.8, 0.0, 1.0, false)
	private val modMenuKeybindSetting: KeybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_RSHIFT)
	private val capeNameSetting = TextSetting(TranslateText.CUSTOM_CAPE, this, "None")
	private val clickEffectsSetting: BooleanSetting = BooleanSetting(TranslateText.CLICK_EFFECT, this, true)
	private val soundsUISetting: BooleanSetting = BooleanSetting(TranslateText.UI_SOUNDS, this, true)

	// Not saved as a mod setting: the language is stored in the profile's Appearance block and kept in sync by LanguageManager
	private val languageSetting: ComboSetting = ComboSetting(TranslateText.LANGUAGE, this, Language.ENGLISHGB, ArrayList(Language.entries.map { Option(it) }), dropdown = true, saved = false)


	init {
		instance = this
		Shindo.getInstance().getLanguageManager().bind(languageSetting)
	}

	override fun setup() {
		this.setHide(true)
		this.setToggled(true)
	}

	@EventTarget
	fun onKey(event: EventKey) {
		if (event.keyCode == modMenuKeybindSetting.getKeyCode()) {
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

	fun getClickEffectsSetting(): BooleanSetting {
		return clickEffectsSetting
	}

	fun getSoundsUISetting(): BooleanSetting {
		return soundsUISetting
	}

	fun getVolumeSetting(): NumberSetting {
		return volumeSetting
	}

	fun getLanguageSetting(): ComboSetting {
		return languageSetting
	}

	fun getModThemeSetting(): ComboSetting {
		return modThemeSetting
	}

	fun getModLayoutSetting(): ComboSetting {
		return modLayoutSetting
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
		return capeNameSetting.getText()
	}

	fun setCapeConfigName(a: String) {
		capeNameSetting.setText(a)
	}

	companion object {
		private lateinit var instance: InternalSettingsMod

		@JvmStatic
		fun getInstance(): InternalSettingsMod {
			return instance
		}
	}
}
