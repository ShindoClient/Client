package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.management.mods.settings.impl.*;
import com.shindoclient.management.nanovg.font.Icons;
import org.lwjgl.input.Keyboard;

import com.shindoclient.Shindo;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventKey;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.combo.Option;

public class InternalSettingsMod extends Mod {

	private static InternalSettingsMod instance;

	private final ComboSetting modThemeSetting = new ComboSetting(TranslateText.HUD_THEME, this, TranslateText.NORMAL, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.NORMAL), new Option(TranslateText.GLOW), new Option(TranslateText.OUTLINE), new Option(TranslateText.VANILLA),
			new Option(TranslateText.OUTLINE_GLOW), new Option(TranslateText.VANILLA_GLOW), new Option(TranslateText.SHADOW),
			new Option(TranslateText.DARK), new Option(TranslateText.LIGHT), new Option(TranslateText.RECT), new Option(TranslateText.MODERN),
			new Option(TranslateText.TEXT), new Option(TranslateText.GRADIENT_SIMPLE))));

	private final BooleanSetting blurSetting = new BooleanSetting(TranslateText.UI_BLUR, this, true);

	private final NumberSetting blurStrengthSetting = new NumberSetting(TranslateText.BLUR_STRENGTH, this, 10, 1, 20, false);

	private final BooleanSetting mcFontSetting = new BooleanSetting(TranslateText.MC_FONT, this, false);

	private final NumberSetting volumeSetting = new NumberSetting(TranslateText.VOLUME, this, 0.8, 0, 1, false);

	private final KeybindSetting modMenuKeybindSetting = new KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_RSHIFT);

	private final TextSetting capeNameSetting = new TextSetting(TranslateText.CUSTOM_CAPE, this, "None");

	private final BooleanSetting clickEffectsSetting = new BooleanSetting(TranslateText.CLICK_EFFECT, this, true);

	private final BooleanSetting soundsUISetting = new BooleanSetting(TranslateText.UI_SOUNDS, this, true);

	public InternalSettingsMod() {
		super(Icons.GLIDE, TranslateText.NONE, TranslateText.NONE, ModCategory.OTHER, "", false);

		instance = this;
	}

	@Override
	public void setup() {
		this.setHide(true);
		this.setToggled(true);
	}

	@EventTarget
	public void onKey(EventKey event) {
		if(event.getKeyCode() == modMenuKeybindSetting.getKeyCode()) {
			mc.displayGuiScreen(Shindo.getInstance().getModMenu());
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

	public static InternalSettingsMod getInstance() {return instance;}

	public BooleanSetting getClickEffectsSetting(){return clickEffectsSetting;}

	public BooleanSetting getSoundsUISetting(){return soundsUISetting;}

	public NumberSetting getVolumeSetting() {return volumeSetting;}

	public ComboSetting getModThemeSetting() {return modThemeSetting;}

	public BooleanSetting getBlurSetting() {return blurSetting;}

	public NumberSetting getBlurStrengthSetting() {return blurStrengthSetting;}

	public KeybindSetting getModMenuKeybindSetting() {return modMenuKeybindSetting;}

	public BooleanSetting getMCHUDFont() {return mcFontSetting;}

	public String getCapeConfigName(){return capeNameSetting.getText();}

	public void setCapeConfigName(String a){capeNameSetting.setText(a);}
}
