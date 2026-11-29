package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventPlaySound;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class SoundModifierMod extends Mod {

	private NumberSetting noteSetting = new NumberSetting(TranslateText.NOTE, this, 100, 0, 100, true);
	private NumberSetting tntSetting = new NumberSetting(TranslateText.TNT, this, 100, 0, 100, true);
	private NumberSetting portalSetting = new NumberSetting(TranslateText.PORTAL, this, 100, 0, 100, true);
	private NumberSetting stepSetting = new NumberSetting(TranslateText.STEP, this, 100, 0, 100, true);
	private NumberSetting mobsSetting = new NumberSetting(TranslateText.MOBS, this, 100, 0, 100, true);
	private NumberSetting recordsSetting = new NumberSetting(TranslateText.RECORDS, this, 100, 0, 100, true);
	private NumberSetting fireworksSetting = new NumberSetting(TranslateText.FIREWORKS, this, 100, 0, 100, true);
	
	public SoundModifierMod() {
		super(Icons.HEADPHONES_SOUND_WAVE_24, TranslateText.SOUND_MODIFIER, TranslateText.SOUND_MODIFIER_DESCRIPTION, ModCategory.OTHER, "", false);
	}

	@EventTarget
	public void onPlaySound(EventPlaySound event) {
		
		if(event.getSoundName().startsWith("fireworks")) {
			event.setVolume(fireworksSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().startsWith("records")) {
			event.setVolume(recordsSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().startsWith("step")) {
			event.setVolume(stepSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().contains("mob")) {
			event.setVolume(mobsSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().startsWith("note")) {
			event.setVolume(noteSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().equals("game.tnt.primed") || event.getSoundName().equals("random.explode") || event.getSoundName().equals("creeper.primed")) {
			event.setVolume(tntSetting.getValueInt() / 100F);
		}
		
		if(event.getSoundName().startsWith("portal")) {
			event.setVolume(portalSetting.getValueInt() / 100F);
		}
	}
}
