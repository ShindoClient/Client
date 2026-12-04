package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.util.*

class InventoryMod: Mod(Lucide.GRID_24, TranslateText.INVENTORY, TranslateText.INVENTORY_DESCRIPTION, ModCategory.OTHER, "", false) {
	@JvmField val animationSetting: BooleanSetting = BooleanSetting(TranslateText.ANIMATION, this, false)
	@JvmField val animationTypeSetting: ComboSetting = ComboSetting(TranslateText.ANIMATION_TYPE, this, TranslateText.NORMAL, ArrayList<Option?>(Arrays.asList<Option?>(Option(TranslateText.NORMAL), Option(TranslateText.BACKIN))))
	@JvmField val backgroundSetting: BooleanSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)
	@JvmField val preventPotionShiftSetting: BooleanSetting = BooleanSetting(TranslateText.PREVENT_POTION_SHIFT, this, true)
	@JvmField val particleSetting: BooleanSetting = BooleanSetting(TranslateText.PARTICLE, this, false)

	init {
		instance = this
	}

	companion object {
		@JvmField val instance: InventoryMod?
	}
}
