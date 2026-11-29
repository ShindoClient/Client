package com.shindoclient.management.mods.impl;

import java.awt.Color;

import com.shindoclient.Shindo;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventHitOverlay;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.ColorSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class HitColorMod extends Mod {

	private BooleanSetting customColorSetting = new BooleanSetting(TranslateText.CUSTOM_COLOR, this, false);
	private ColorSetting colorSetting = new ColorSetting(TranslateText.COLOR, this, new Color(255, 0, 0), false);
    private NumberSetting alphaSetting = new NumberSetting(TranslateText.ALPHA, this, 0.45, 0, 1.0, false);
    
	public HitColorMod() {
		super(Icons.TAP_DOUBLE_24, TranslateText.HIT_COLOR, TranslateText.HIT_COLOR_DESCRIPTION, ModCategory.RENDER, "", false);
	}

	@EventTarget
	public void onHitOverlay(EventHitOverlay event) {
		
		AccentColor currentColor = Shindo.getInstance().getColorManager().getCurrentColor();
		Color lastColor = customColorSetting.isToggled() ? colorSetting.getColor() : currentColor.getInterpolateColor();
		
		event.setRed(lastColor.getRed() / 255F);
		event.setGreen(lastColor.getGreen() / 255F);
		event.setBlue(lastColor.getBlue() / 255F);
		event.setAlpha(alphaSetting.getValueFloat());
	}
}
