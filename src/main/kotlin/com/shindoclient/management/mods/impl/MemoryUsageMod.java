package com.shindoclient.management.mods.impl;

import java.util.ArrayList;
import java.util.Arrays;

import com.shindoclient.Shindo;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.ComboSetting;
import com.shindoclient.management.mods.settings.impl.combo.Option;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;
import com.shindoclient.animation.simple.SimpleAnimation;

public class MemoryUsageMod extends SimpleHUDMod {

	private SimpleAnimation animation = new SimpleAnimation();
	
	private ComboSetting designSetting = new ComboSetting(TranslateText.DESIGN, this, TranslateText.SIMPLE, new ArrayList<Option>(Arrays.asList(
			new Option(TranslateText.SIMPLE), new Option(TranslateText.FANCY))));
	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public MemoryUsageMod() {
		super(Icons.MEMORY_16, TranslateText.MEMORY_USAGE, TranslateText.MEMORY_USAGE_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		
		Option design = designSetting.getOption();
		NanoVGManager nvg = Shindo.getInstance().getNanoVGManager();
		
		if(design.getTranslate().equals(TranslateText.SIMPLE)) {
			this.draw();
		}else {
			drawNanoVG(nvg);
		}
	}
	
	private void drawNanoVG(NanoVGManager nvg) {
		
		animation.setAnimation(((this.getUsingMemory() / 100F) * 360), 16);
		
		this.drawBackground(54, 60);
		this.drawCenteredText("Memory", 27, 9, 9, getHudFont(1));
		this.drawCenteredText(this.getUsingMemory() + "%", 27, 36F, 9, getHudFont(1));

		this.drawArc(27, 35.5F, 16.5F, -90, 360, 1.6F, this.getFontColor(120));
		this.drawArc(27, 35.5F, 16.5F, -90, animation.getValue() - 90, 1.6F, this.getFontColor());
		
		this.setWidth(54);
		this.setHeight(60);
	}
	
	@Override
	public String getText() {
		
		String mem = "Mem: " + getUsingMemory() + "%";
		
		return mem;
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.SERVER : null;
	}
	
	private long getUsingMemory() {
		
		Runtime runtime = Runtime.getRuntime();
		
		return (runtime.totalMemory() - runtime.freeMemory()) * 100L / runtime.maxMemory();
	}
}
