package com.shindoclient.management.mods.impl;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.notification.NotificationType;

public class Items2DMod extends Mod {

	private static Items2DMod instance;
	
	public Items2DMod() {
		super(Icons.SQUARE_MULTIPLE_24, TranslateText.ITEMS_2D, TranslateText.ITEMS_2D_DESCRIPTION, ModCategory.RENDER, "", false);
		
		instance = this;
	}

	@Override
	public void onEnable() {
		super.onEnable();
		
		if(ItemPhysicsMod.getInstance().isToggled()) {
			ItemPhysicsMod.getInstance().setToggled(false);
			Shindo.getInstance().getNotificationManager().post(TranslateText.ITEM_PHYSICS.getText(),  "Disabled due to incompatibility" , NotificationType.WARNING);
		}
	}
	
	public static Items2DMod getInstance() {
		return instance;
	}
}
