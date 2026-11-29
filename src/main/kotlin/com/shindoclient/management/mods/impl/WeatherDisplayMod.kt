package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.SimpleHUDMod;
import com.shindoclient.management.mods.settings.impl.BooleanSetting;
import com.shindoclient.management.nanovg.font.Icons;
import com.shindoclient.management.nanovg.font.LegacyIcon;
import net.minecraft.util.BlockPos;
import net.minecraft.world.chunk.Chunk;

public class WeatherDisplayMod extends SimpleHUDMod {

	private BooleanSetting iconSetting = new BooleanSetting(TranslateText.ICON, this, true);
	
	public WeatherDisplayMod() {
		super(Icons.WEATHER_RAIN_SHOWERS_DAY_24, TranslateText.WEATHER_DISPLAY, TranslateText.WEATHER_DISPLAY_DESCRIPTION, "", false);
	}

	@EventTarget
	public void onRender2D(EventNVG event) {
		this.draw();
	}
	
	@Override
	public String getText() {
		
		String biome = "";
		String prefix = "Weather: ";
		Chunk chunk = mc.theWorld.getChunkFromBlockCoords(new BlockPos(mc.thePlayer));
		biome = chunk.getBiome(new BlockPos(mc.thePlayer), this.mc.theWorld.getWorldChunkManager()).biomeName;
		
		if(mc.theWorld.isRaining()) {
			if(biome.contains("Extreme Hills") && mc.thePlayer.posY > 100) {
				return prefix + "Snowing";
			}else {
				return prefix + "Raining";
			}
		}
		
		if(mc.theWorld.isThundering()) {
			return prefix + "Thundering";
		}
		
		return prefix + "Cleaning";
	}
	
	@Override
	public String getIcon() {
		
		String biome = "";
		Chunk chunk = mc.theWorld.getChunkFromBlockCoords(new BlockPos(mc.thePlayer));
		biome = chunk.getBiome(new BlockPos(mc.thePlayer), this.mc.theWorld.getWorldChunkManager()).biomeName;
		
		String iconFont = LegacyIcon.SUN;
		
		if(mc.theWorld.isRaining()) {
			if(biome.contains("Extreme Hills") && mc.thePlayer.posY > 100) {
				iconFont = LegacyIcon.CLOUD_SNOW;
			}else {
				iconFont = LegacyIcon.CLOUD_RAIN;
			}
		}
		
		if(mc.theWorld.isThundering()) {
			iconFont = LegacyIcon.CLOUD_LIGHTING;
		}
		
		return iconSetting.isToggled() ? iconFont : null;
	}
}
