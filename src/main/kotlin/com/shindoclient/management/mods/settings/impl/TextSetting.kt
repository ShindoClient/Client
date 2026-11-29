package com.shindoclient.management.mods.settings.impl;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.settings.Setting;

public class TextSetting extends Setting {

	private String defaultText, text;
	
	public TextSetting(TranslateText tText, Mod parent, String text) {
		super(tText, parent);
		this.text = text;
		this.defaultText = text;
		
		Shindo.getInstance().getModManager().addSettings(this);
	}
	
	@Override
	public void reset() {
		this.text = defaultText;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getDefaultText() {
		return defaultText;
	}
}
