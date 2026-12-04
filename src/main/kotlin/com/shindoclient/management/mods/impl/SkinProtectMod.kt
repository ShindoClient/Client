package com.shindoclient.management.mods.impl

import com.mojang.util.UUIDTypeAdapter
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventLocationSkin
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.util.ResourceLocation

class SkinProtectMod: Mod(Lucide.PERSON_LOCK_24, TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false) {
	@EventTarget
	fun onLocationSkin(event: EventLocationSkin) {
		val uuid = UUIDTypeAdapter.fromUUID(event.playerInfo.gameProfile.id)
		val pUuid = UUIDTypeAdapter.fromUUID(mc.thePlayer.gameProfile.id)

		if (uuid == pUuid) {
			event.isCancelled = true
			event.skin = ResourceLocation("textures/entity/steve.png")
		}
	}
}
