package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventFireOverlay;
import com.shindoclient.events.impl.EventRenderPumpkinOverlay;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class OverlayEditorMod extends Mod {

	private BooleanSetting hidePumpkinSetting = new BooleanSetting(TranslateText.HIDE_PUMPKIN, this, false);
	private BooleanSetting hideFireSetting = new BooleanSetting(TranslateText.HIDE_FIRE, this, false);
	
	public OverlayEditorMod() {
		super(Icons.PROHIBITED_MULTIPLE_24, TranslateText.OVERLAY_EDITOR, TranslateText.OVERLAY_EDITOR_DESCRIPTION, ModCategory.RENDER, "", false);
	}
	
	@EventTarget
	public void onRenderPumpkinOverlay(EventRenderPumpkinOverlay event) {
		event.setCancelled(hidePumpkinSetting.isToggled());
	}
	
	@EventTarget
	public void onFireOverlay(EventFireOverlay event) {
		event.setCancelled(hideFireSetting.isToggled());
	}
}
