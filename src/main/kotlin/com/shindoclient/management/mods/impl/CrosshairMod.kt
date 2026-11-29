package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import net.minecraft.client.Minecraft
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import com.shindoclient.utils.GlUtils
import com.shindoclient.events.impl.EventRenderCrosshair
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.util.ResourceLocation

class CrosshairMod : Mod(Icons.ADD_SQUARE_24, TranslateText.CROSSHAIR, TranslateText.CROSSHAIR_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val hideThirdPersonViewSetting = BooleanSetting(TranslateText.HIDE_THIRD_PERSON_VIEW, this, false)
    private val customCrosshairSetting = BooleanSetting(TranslateText.CUSTOM_CROSSHAIR, this, false)
    private val typeSetting = NumberSetting(TranslateText.TYPE, this, 1.0, 0.0, 8.0, true)
    private val scaleSetting = NumberSetting(TranslateText.SCALE, this, 1.0, 0.3, 2.0, false)

    @EventTarget fun onRenderCrosshair(event: EventRenderCrosshair) {
        val sr = ScaledResolution(Minecraft.getMinecraft())

        if ((hideThirdPersonViewSetting.isToggled() && mc.gameSettings.thirdPersonView != 0)) {
            event.setCancelled(true)
        }

        if (customCrosshairSetting.isToggled()) {
            event.setCancelled(true)

            if ((!hideThirdPersonViewSetting.isToggled()) || (hideThirdPersonViewSetting.isToggled() && mc.gameSettings.thirdPersonView == 0)) {
                val index = typeSetting.getValueInt()

                GlStateManager.enableBlend()
                GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0)
                GlStateManager.enableAlpha()
                GlStateManager.enableDepth()
                mc.getTextureManager().bindTexture(ResourceLocation("shindo/crosshair.png"))
                GlUtils.startScale((sr.getScaledWidth() / 2 - 7).toFloat(), (sr.getScaledHeight() / 2 - 7).toFloat(), 16f, 16f, scaleSetting.getValueFloat())
                RenderUtils.drawTexturedModalRect(sr.getScaledWidth() / 2 - 7, sr.getScaledHeight() / 2 - 7, index * 16, 0, 16, 16)
                GlUtils.stopScale()
            }
        }
    }
}
