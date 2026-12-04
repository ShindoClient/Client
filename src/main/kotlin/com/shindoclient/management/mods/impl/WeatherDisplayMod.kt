package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.util.BlockPos

class WeatherDisplayMod: SimpleHUDMod(Lucide.WEATHER_RAIN_SHOWERS_DAY_24, TranslateText.WEATHER_DISPLAY, TranslateText.WEATHER_DISPLAY_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		this.draw()
	}

	override fun getText(): String {
		var biome = ""
		val prefix = "Weather: "
		val chunk = mc.theWorld.getChunkFromBlockCoords(BlockPos(mc.thePlayer))
		biome = chunk.getBiome(BlockPos(mc.thePlayer), this.mc.theWorld.worldChunkManager).biomeName

		if (mc.theWorld.isRaining) {
			if (biome.contains("Extreme Hills") && mc.thePlayer.posY > 100) {
				return prefix + "Snowing"
			} else {
				return prefix + "Raining"
			}
		}

		if (mc.theWorld.isThundering) {
			return prefix + "Thundering"
		}

		return prefix + "Cleaning"
	}

	override fun getIcon(): String? {
		var biome = ""
		val chunk = mc.theWorld.getChunkFromBlockCoords(BlockPos(mc.thePlayer))
		biome = chunk.getBiome(BlockPos(mc.thePlayer), this.mc.theWorld.worldChunkManager).biomeName

		var iconFont = Lucide.SUN

		if (mc.theWorld.isRaining) {
			if (biome.contains("Extreme Hills") && mc.thePlayer.posY > 100) {
				iconFont = Lucide.CLOUD_SNOW
			} else {
				iconFont = Lucide.CLOUD_RAIN
			}
		}

		if (mc.theWorld.isThundering) {
			iconFont = Lucide.CLOUD_LIGHTING
		}

		return if (iconSetting.isToggled()) iconFont else null
	}
}
