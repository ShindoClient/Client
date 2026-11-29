package com.shindoclient.management.mods.settings.impl;

import java.io.File;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.settings.Setting;

public class SoundSetting extends Setting {

	private File sound;
	
	public SoundSetting(TranslateText nameTranslate, Mod parent) {
		super(nameTranslate, parent);
		
		this.sound = null;
		
		Shindo.getInstance().getModManager().addSettings(this);
	}

	@Override
	public void reset() {
		this.sound = null;
	}

	public File getSound() {
		return sound;
	}

	public void setSound(File sound) {
		this.sound = sound;
	}
}
