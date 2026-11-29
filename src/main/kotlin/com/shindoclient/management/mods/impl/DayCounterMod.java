package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;

public class DayCounterMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public DayCounterMod() {
		super(Icons.TIME_AND_WEATHER_24, TranslateText.DAY_COUNTER, TranslateText.DAY_COUNTER_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@Override
	public String getText() {
		
		long time = mc.theWorld.getWorldInfo().getWorldTotalTime() / 24000L;
		
		return time + " Day" + (time != 1L ? "s" :"");
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.SUNRISE : null;
	}
}
