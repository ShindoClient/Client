package com.shindoclient.management.mods.impl;

import java.util.ArrayList;

import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.nanovg.font.Icons;
import org.lwjgl.input.Mouse;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventClickMouse;
import com.shindoclient.events.impl.EventTick;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.LegacyIcon;

public class CPSDisplayMod extends SimpleHUDMod {

	private ArrayList<Long> leftPresses = new ArrayList<Long>();
	private ArrayList<Long> rightPresses = new ArrayList<Long>();
	
	private BooleanSetting rightClickSetting = new BooleanSetting(TranslateText.RIGHT_CLICK, this, true);
	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public CPSDisplayMod() {
		super(Icons.CURSOR_CLICK_24, TranslateText.CPS_DISPLAY, TranslateText.CPS_DISPLAY_DESCRIPTION, "", false);
	}
	
	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@EventTarget
	public void onClickMouse(EventClickMouse event) {
		
		if(Mouse.getEventButtonState()) {
			
			if(event.getButton() == 0) {
				leftPresses.add(System.currentTimeMillis());
			}
			
			if(event.getButton() == 1) {
				rightPresses.add(System.currentTimeMillis());
			}
		}
	}
	
	@EventTarget
	public void onTick(EventTick event) {
		leftPresses.removeIf(t -> System.currentTimeMillis() - t > 1000);
		rightPresses.removeIf(t -> System.currentTimeMillis() - t > 1000);
	}
	
	@Override
	public String getText() {
		return (rightClickSetting.isToggled() ? leftPresses.size() + " | " + rightPresses.size() : leftPresses.size()) + " CPS";
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.MOUSE_POINTER : null;
	}
}
