package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.notification.NotificationType

class Items2DMod: Mod(Lucide.SQUARE_MULTIPLE_24, TranslateText.ITEMS_2D, TranslateText.ITEMS_2D_DESCRIPTION, ModCategory.RENDER, "", false) {
	init {
		instance = this
	}

	override fun onEnable() {
		super.onEnable()

		if (ItemPhysicsMod.Companion.getInstance().isToggled()) {
			ItemPhysicsMod.Companion.getInstance().setToggled(false)
			Shindo.getInstance().getNotificationManager().post(TranslateText.ITEM_PHYSICS.getText(), "Disabled due to incompatibility", NotificationType.WARNING)
		}
	}

	companion object {
		@JvmField val instance: Items2DMod?
	}
}
