package com.shindoclient.management.mods.settings.impl;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.settings.Setting;

public class BooleanSetting extends Setting {

	private boolean defaultValue, toggled;
	
	public BooleanSetting(TranslateText text, Mod parent, boolean toggled) {
		super(text, parent);
		
		this.toggled = toggled;
		this.defaultValue = toggled;
		
		Shindo.getInstance().getModManager().addSettings(this);
	}
	
	@Override
	public void reset() {
		this.toggled = defaultValue;
	}
	
	public boolean isToggled() {
		return toggled;
	}

	public void setToggled(boolean toggle) {
		this.toggled = toggle;
	}

	public boolean isDefaultValue() {
		return defaultValue;
	}
}
