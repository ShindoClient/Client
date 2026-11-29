package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;

public class NameDisplayMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	private ComboSetting prefixSetting = new ComboSetting(TranslateText.PREFIX, this, TranslateText.NAME, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.NAME), new Option(TranslateText.IGN))));
	
	public NameDisplayMod() {
		super(Icons.TAG_24, TranslateText.NAME_DISPLAY, TranslateText.NAME_DISPLAY_DESCRIPTION, "", false);
	}

	@Override
	public String getText() {
		
		Option option = prefixSetting.getOption();
		String prefix = "null";
		
		if(option.getTranslate().equals(TranslateText.NAME)) {
			prefix = "Name";
		}
		
		if(option.getTranslate().equals(TranslateText.IGN)) {
			prefix = "Ign";
		}
		
		return prefix + ": " + mc.thePlayer.getGameProfile().getName();
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.USER : null;
	}
}
