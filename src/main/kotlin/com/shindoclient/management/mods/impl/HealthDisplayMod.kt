package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;

public class HealthDisplayMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public HealthDisplayMod() {
		super(Icons.CLIPBOARD_HEART_24, TranslateText.HEALTH_DISPLAY, TranslateText.HEALTH_DISPLAY_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@Override
	public String getText() {
		return (int) mc.thePlayer.getHealth() + " Health";
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.HEART : null;
	}
}
