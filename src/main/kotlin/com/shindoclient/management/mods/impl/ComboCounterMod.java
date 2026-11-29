package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventAttackEntity;
import com.shindoclient.events.impl.EventDamageEntity;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.events.impl.EventTick;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;

public class ComboCounterMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	private long hitTime = -1;
	private int combo, possibleTarget;
	
	public ComboCounterMod() {
		super(Icons.SHIFTS_30_MINUTES_24, TranslateText.COMBO_COUNTER, TranslateText.COMBO_COUNTER_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@EventTarget
	public void onTick(EventTick event) {
		if((System.currentTimeMillis() - hitTime) > 2000) {
			combo = 0;
		}
	}
	
	@EventTarget
	public void onAttackEntity(EventAttackEntity event) {
		possibleTarget = event.getEntity().getEntityId();
	}
	
	@EventTarget
	public void onDamageEntity(EventDamageEntity event) {
		if(event.getEntity().getEntityId() == possibleTarget) {
			combo++;
			possibleTarget = -1;
			hitTime = System.currentTimeMillis();
		} else if(event.getEntity() == mc.thePlayer) {
			combo = 0;
		}
	}
	
	@Override
	public String getText() {
		if(combo == 0) {
			return "No Combo";
		}else {
			return combo + " Combo";
		}
	}
	
	@Override
	public String getIcon() {
		return iconSetting.isToggled() ? LegacyIcon.BAR_CHERT : null;
	}
}
