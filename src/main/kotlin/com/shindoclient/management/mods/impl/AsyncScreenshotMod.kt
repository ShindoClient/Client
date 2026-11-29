package com.shindoclient.management.mods.impl;

import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;

public class AsyncScreenshotMod extends Mod {

	private static AsyncScreenshotMod instance;
	
	private BooleanSetting messageSetting = new BooleanSetting(TranslateText.MESSAGE, this, true);
	private BooleanSetting clipboardSetting = new BooleanSetting(TranslateText.CLIPBOARD, this, false);
	
	public AsyncScreenshotMod() {
		super(Icons.SCREENSHOT_24, TranslateText.ASYNC_SCREENSHOT, TranslateText.ASYNC_SCREENSHOT_DESCRIPTION, ModCategory.OTHER, "patcher", false);
		
		instance = this;
	}

	public static AsyncScreenshotMod getInstance() {
		return instance;
	}

	public BooleanSetting getMessageSetting() {
		return messageSetting;
	}

	public BooleanSetting getClipboardSetting() {
		return clipboardSetting;
	}
}
