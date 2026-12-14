package com.shindoclient.management.mods.impl

import com.mojang.util.UUIDTypeAdapter
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventLocationSkin
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.util.ResourceLocation

class SkinProtectMod: Mod(Lucide.UserLock, TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false) {

	private val STEVE_SKIN = ResourceLocation("textures/entity/steve.png")

	@EventTarget
	fun onLocationSkin(event: EventLocationSkin) {
		if (mc.thePlayer == null || event.playerInfo == null || event.playerInfo.gameProfile == null) {
			return
		}

		val uuid = UUIDTypeAdapter.fromUUID(event.playerInfo.gameProfile.id)
		val pUuid = UUIDTypeAdapter.fromUUID(mc.thePlayer.gameProfile.id)

		if (uuid == pUuid) {
			event.isCancelled = true
			event.skin = STEVE_SKIN
		}
	}
}