package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventRenderItemInFirstPerson;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.client.renderer.GlStateManager;

public class CustomHeldItemsMod extends Mod {

	private NumberSetting xSetting = new NumberSetting(TranslateText.X, this, 0.75, -1, 1, false);
	private NumberSetting ySetting = new NumberSetting(TranslateText.Y, this, -0.15, -1, 1, false);
	private NumberSetting zSetting = new NumberSetting(TranslateText.Z, this, -1, -1, 1, false);
	
	private NumberSetting xScaleSetting = new NumberSetting(TranslateText.X_SCALE, this, 1, 0, 1, false);
	private NumberSetting yScaleSetting = new NumberSetting(TranslateText.Y_SCALE, this, 1, 0, 1, false);
	private NumberSetting zScaleSetting = new NumberSetting(TranslateText.Z_SCALE, this, 1, 0, 1, false);
	
	public CustomHeldItemsMod() {
		super(Icons.DESIGN_IDEAS_24, TranslateText.CUSTOM_HELD_ITEMS, TranslateText.CUSTOM_HELD_ITEMS_DESCRIPTION, ModCategory.RENDER, "holdsword", false);
	}

	@EventTarget
	public void onRenderItemInFirstPerson(EventRenderItemInFirstPerson event) {
		GlStateManager.translate(xSetting.getValueFloat(), ySetting.getValueFloat(), zSetting.getValueFloat());
		GlStateManager.scale(xScaleSetting.getValueFloat(), yScaleSetting.getValueFloat(), zScaleSetting.getValueFloat());
	}
}
