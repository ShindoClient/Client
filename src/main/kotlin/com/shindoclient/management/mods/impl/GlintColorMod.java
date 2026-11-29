package com.shindoclient.management.mods.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.Shindo;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.ColorSetting;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.ColorUtils;

public class GlintColorMod extends Mod {

	private static GlintColorMod instance;
	
	private ComboSetting typeSetting = new ComboSetting(TranslateText.TYPE, this, TranslateText.SYNC, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.SYNC), new Option(TranslateText.RAINBOW), new Option(TranslateText.CUSTOM))));
	
	private ColorSetting colorSetting = new ColorSetting(TranslateText.COLOR, this, Color.RED, false);	
	
	public GlintColorMod() {
		super(Icons.LAYER_24, TranslateText.GLINT_COLOR, TranslateText.GLINT_COLOR_DESCRIPTION, ModCategory.RENDER, "changeru", false);
		
		instance = this;
	}

	public static GlintColorMod getInstance() {
		return instance;
	}

	public Color getGlintColor() {
		
		Option type = typeSetting.getOption();
		
		if(type.getTranslate().equals(TranslateText.SYNC)) {
			
			AccentColor currentColor = Shindo.getInstance().getColorManager().getCurrentColor();
			
			return currentColor.getInterpolateColor();
		}else if(type.getTranslate().equals(TranslateText.RAINBOW)) {
			return ColorUtils.getRainbow(0, 25, 255);
		}else if(type.getTranslate().equals(TranslateText.CUSTOM)) {
			return ColorUtils.applyAlpha(colorSetting.getColor(), 255);
		}else {
			return Color.RED;
		}
	}
}
