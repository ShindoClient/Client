package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventUpdate;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.utils.ServerUtils;
import net.minecraft.entity.Entity;

public class FPSBoostMod extends Mod {

	private static FPSBoostMod instance;

	private BooleanSetting chunkDelaySetting = new BooleanSetting(TranslateText.CHUNK_DELAY, this, false);
	private NumberSetting delaySetting = new NumberSetting(TranslateText.DELAY, this, 5, 1, 12, true);
	private BooleanSetting removeBotSetting = new BooleanSetting(TranslateText.REMOVE_BOT, this, false);
	
	public FPSBoostMod() {
		super(Icons.FPS_960_24, TranslateText.FPS_BOOST, TranslateText.FPS_BOOST_DESCRIPTION, ModCategory.OTHER, "framespatcherperformance", false);
		
		instance = this;
	}
	
	@EventTarget
	public void onUpdate(EventUpdate event) {
		
		if(removeBotSetting.isToggled()) {
			for(Entity entity : mc.theWorld.loadedEntityList) {
				if(entity.isInvisible() && !ServerUtils.isInTablist(entity)) {
					mc.theWorld.removeEntity(entity);
				}
			}
		}
	}
    
	public static FPSBoostMod getInstance() {
		return instance;
	}

	public BooleanSetting getChunkDelaySetting() {
		return chunkDelaySetting;
	}

	public NumberSetting getDelaySetting() {
		return delaySetting;
	}
}
