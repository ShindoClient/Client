package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventLocationSkin
import com.mojang.util.UUIDTypeAdapter
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.util.ResourceLocation

class SkinProtectMod : Mod(Icons.PERSON_LOCK_24, TranslateText.SKIN_PROTECT, TranslateText.SKIN_PROTECT_DESCRIPTION, ModCategory.PLAYER, "nickhider", false) {
    @EventTarget fun onLocationSkin(event: EventLocationSkin) {
        val uuid = UUIDTypeAdapter.fromUUID(event.getPlayerInfo().getGameProfile().getId())
        val pUuid = UUIDTypeAdapter.fromUUID(mc.thePlayer.getGameProfile().getId())

        if (uuid == pUuid) {
            event.setCancelled(true)
            event.setSkin(ResourceLocation("textures/entity/steve.png"))
        }
    }
}
