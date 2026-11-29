package com.shindoclient.ui.comp.impl;

import java.awt.Color;

import org.lwjgl.input.Keyboard;

import com.shindoclient.Shindo;
import com.shindoclient.management.color.AccentColor;
import com.shindoclient.management.color.ColorManager;
import com.shindoclient.management.mods.settings.impl.KeybindSetting;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Fonts;
import com.shindoclient.ui.comp.Comp;
import com.shindoclient.utils.mouse.MouseUtils;

public class CompKeybind extends Comp {

	private KeybindSetting setting;
	private float width;
	private boolean binding;
	
	public CompKeybind(float x, float y, float width, KeybindSetting setting) {
		super(x, y);
		this.setting = setting;
		this.width = width;
	}
	
	public CompKeybind(float width, KeybindSetting setting) {
		super(0, 0);
		this.width = width;
		this.setting = setting;
	}

	@Override
	public void draw(int mouseX, int mouseY, float partialTicks) {
		
		Shindo instance = Shindo.getInstance();
		NanoVGManager nvg = instance.getNanoVGManager();
		ColorManager colorManager = instance.getColorManager();
		AccentColor accentColor = colorManager.getCurrentColor();
		
		String info = binding ? "Binding..." : Keyboard.getKeyName(setting.getKeyCode());
		
		nvg.drawGradientRoundedRect(this.getX(), this.getY(), width, 16, 4, accentColor.getColor1(), accentColor.getColor2());
		
		nvg.drawCenteredText(info, this.getX() + (width / 2), this.getY() + 9f, new Color(255, 255, 255), 8, Fonts.REGULAR);
	}
	
	@Override
	public void mouseClicked(int mouseX, int mosueY, int mouseButton) {
		if(MouseUtils.isInside(mouseX, mosueY, this.getX(), this.getY(), width, 16) && mouseButton == 0) {
			binding = !binding;
		}
	}
	
	@Override
	public void keyTyped(char typedChar, int keyCode) {
		
		if(binding) {
			
			if(keyCode == Keyboard.KEY_ESCAPE) {
				setting.setKeyCode(Keyboard.KEY_NONE);
				binding = false;
				return;
			}
			
			setting.setKeyCode(keyCode);
			binding = false;
		}
	}

	public boolean isBinding() {
		return binding;
	}
}
