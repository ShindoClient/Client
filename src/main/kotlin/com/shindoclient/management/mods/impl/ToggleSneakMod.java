package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventKey;
import com.shindoclient.events.impl.EventUpdate;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;

public class ToggleSneakMod extends Mod {

	private boolean toggle;
	
	public ToggleSneakMod() {
		super(Icons.KEYBOARD_SHIFT_24, TranslateText.TOGGLE_SNEAK, TranslateText.TOGGLE_SNEAK_DESCRIPTION, ModCategory.PLAYER, "sprint", false);
	}

	@Override
	public void setup() {
		toggle = false;
	}
	
	@EventTarget
	public void onKey(EventKey event) {
		if(event.getKeyCode() == mc.gameSettings.keyBindSneak.getKeyCode()) {
			toggle = !toggle;
		}
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		if(mc.currentScreen instanceof Gui) {
			setSneak(false);
		}else {
			setSneak(toggle);
		}
	}
	
	@Override
	public void onDisable() {
		super.onDisable();
		toggle = false;
		setSneak(false);
	}
	
	private void setSneak(boolean state) {
		KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), state);
	}
}
