package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import com.shindoclient.events.impl.EventRenderItemInFirstPerson
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod

class CustomHeldItemsMod : Mod(Icons.DESIGN_IDEAS_24, TranslateText.CUSTOM_HELD_ITEMS, TranslateText.CUSTOM_HELD_ITEMS_DESCRIPTION, ModCategory.RENDER, "holdsword", false) {
    private val xSetting = NumberSetting(TranslateText.X, this, 0.75, -1.0, 1.0, false)
    private val ySetting = NumberSetting(TranslateText.Y, this, -0.15, -1.0, 1.0, false)
    private val zSetting = NumberSetting(TranslateText.Z, this, -1.0, -1.0, 1.0, false)

    private val xScaleSetting = NumberSetting(TranslateText.X_SCALE, this, 1.0, 0.0, 1.0, false)
    private val yScaleSetting = NumberSetting(TranslateText.Y_SCALE, this, 1.0, 0.0, 1.0, false)
    private val zScaleSetting = NumberSetting(TranslateText.Z_SCALE, this, 1.0, 0.0, 1.0, false)

    @EventTarget fun onRenderItemInFirstPerson(event: EventRenderItemInFirstPerson?) {
        GlStateManager.translate(xSetting.getValueFloat(), ySetting.getValueFloat(), zSetting.getValueFloat())
        GlStateManager.scale(xScaleSetting.getValueFloat(), yScaleSetting.getValueFloat(), zScaleSetting.getValueFloat())
    }
}
