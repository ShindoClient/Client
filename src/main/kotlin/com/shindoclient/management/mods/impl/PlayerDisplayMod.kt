package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import net.minecraft.client.Minecraft
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.GlStateManager
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import net.minecraft.client.renderer.RenderHelper
import net.minecraft.client.renderer.OpenGlHelper
import com.shindoclient.events.EventTarget

class PlayerDisplayMod : HUDMod(Icons.PERSON_BOARD_24, TranslateText.PLAYER_DISPLAY, TranslateText.PLAYER_DISPLAY_DESCRIPTION, "paperdoll", false) {
    private val yawOffsetSetting = NumberSetting(TranslateText.YAW_OFFSET, this, 0.0, -90.0, 120.0, true)

    @EventTarget fun onRender2D(event: EventRender2D) {
        GlStateManager.enableColorMaterial()
        GlStateManager.enableDepth()
        GlStateManager.pushMatrix()
        GlStateManager.translate(this.getX() + (15 * this.getScale()), this.getY() + (58 * this.getScale()), -500.0f)
        GlStateManager.scale(-this.getScale() * 30, this.getScale() * 30, this.getScale() * 30)
        GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f)
        GlStateManager.rotate(mc.thePlayer.rotationYaw + yawOffsetSetting.getValueFloat(), 0.0f, 1.0f, 0.0f)
        GlStateManager.rotate(135.0f, 0.0f, 1.0f, 0.0f)
        RenderHelper.enableStandardItemLighting()
        GlStateManager.rotate(-135.0f, 0.0f, 1.0f, 0.0f)
        val rendermanager = Minecraft.getMinecraft().getRenderManager()

        rendermanager.setRenderShadow(false)
        rendermanager.doRenderEntity(mc.thePlayer, 0.0, 0.0, 0.0, 0.0f, event.getPartialTicks(), true)
        rendermanager.setRenderShadow(true)
        GlStateManager.popMatrix()
        RenderHelper.disableStandardItemLighting()
        GlStateManager.disableRescaleNormal()
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit)
        GlStateManager.disableTexture2D()
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit)

        GlStateManager.enableTexture2D()
        GlStateManager.enableBlend()
        GlStateManager.enableDepth()

        this.setWidth(30)
        this.setHeight(60)
    }
}
