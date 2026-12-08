package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide


class ItemPhysicsMod: Mod(Lucide.ArrowDownSquare, TranslateText.ITEM_PHYSICS, TranslateText.ITEM_PHYSICS_DESCRIPTION, ModCategory.RENDER, "gravity", false) {
	private val speedSetting: NumberSetting = NumberSetting(TranslateText.SPEED, this, 1.0, 0.5, 4.0, false)

	init {
		instance = this
	}

	override fun onEnable() {
		super.onEnable()

		if (Items2DMod.getInstance().isToggled()) {
			Items2DMod.getInstance().setToggled(false)
		}
	}

	fun getSpeedSetting(): NumberSetting {
		return speedSetting
	}

	companion object {
		private lateinit var instance: ItemPhysicsMod

		@JvmStatic
		fun getInstance(): ItemPhysicsMod {
			return instance
		}
	}
}
