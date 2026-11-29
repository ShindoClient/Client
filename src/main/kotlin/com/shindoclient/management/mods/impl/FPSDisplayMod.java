package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;
import net.minecraft.client.Minecraft;

public class FPSDisplayMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public FPSDisplayMod() {
		super(Icons.FPS_30_24, TranslateText.FPS_DISPLAY, TranslateText.FPS_DISPLAY_DESCRIPTION, "", false);
	}
	
	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@Override
	public String getText() {
		return Minecraft.getDebugFPS() + " FPS";
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.MONITOR : null;
	}
}
