package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.EntityLivingBase
import net.minecraft.util.AxisAlignedBB
import net.minecraft.client.renderer.RenderGlobal
import com.shindoclient.events.impl.EventRenderHitbox
import net.minecraft.entity.item.EntityArmorStand
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.Color

class HitBoxMod : Mod(Icons.MAXIMIZE_24, TranslateText.HITBOX, TranslateText.HITBOX_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val eyeHeightColor: Color = Color.RED
    private val lookVectorColor: Color = Color.BLUE

    private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color(255, 255, 255), false)
    private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)
    private val boundingBoxSetting = BooleanSetting(TranslateText.BOUNDING_BOX, this, true)
    private val eyeHeightSetting = BooleanSetting(TranslateText.EYE_HEIGHT, this, true)
    private val lookVectorSetting = BooleanSetting(TranslateText.LOOK_VECTOR, this, true)

    private val lineWidthSetting = NumberSetting(TranslateText.LINE_WIDTH, this, 2.0, 1.0, 5.0, true)

    @EventTarget fun onRenderHitbox(event: EventRenderHitbox) {
        val half = event.getEntity().width / 2.0f

        event.setCancelled(true)

        if (event.getEntity() is EntityArmorStand) {
            return
        }

        GlStateManager.depthMask(false)
        GlStateManager.disableTexture2D()
        GlStateManager.disableLighting()
        GlStateManager.disableCull()
        GlStateManager.enableBlend()
        GL11.glLineWidth(lineWidthSetting.getValueFloat())

        if (boundingBoxSetting.isToggled()) {
            val box = event.getEntity().getEntityBoundingBox()
            val offsetBox = AxisAlignedBB(box.minX - event.getEntity().posX + event.getX(),
                box.minY - event.getEntity().posY + event.getY(), box.minZ - event.getEntity().posZ + event.getZ(),
                box.maxX - event.getEntity().posX + event.getX(), box.maxY - event.getEntity().posY + event.getY(),
                box.maxZ - event.getEntity().posZ + event.getZ())
            val boundingBoxColor = colorSetting.getColor()
            RenderGlobal.drawOutlinedBoundingBox(offsetBox, boundingBoxColor.getRed(), boundingBoxColor.getGreen(), boundingBoxColor.getBlue(), (alphaSetting.getValue() * 255).toInt())
        }

        if (eyeHeightSetting.isToggled() && event.getEntity() is EntityLivingBase) {
            RenderGlobal.drawOutlinedBoundingBox(
                AxisAlignedBB(event.getX() - half, event.getY() + event.getEntity().getEyeHeight() - 0.009999999776482582,
                    event.getZ() - half, event.getX() + half,
                    event.getY() + event.getEntity().getEyeHeight() + 0.009999999776482582, event.getZ() + half),
                eyeHeightColor.getRed(), eyeHeightColor.getGreen(), eyeHeightColor.getBlue(),
                (alphaSetting.getValue() * 255).toInt())
        }

        if (lookVectorSetting.isToggled()) {
            val tessellator = Tessellator.getInstance()
            val worldrenderer = tessellator.getWorldRenderer()

            val look = event.getEntity().getLook(event.getPartialTicks())
            worldrenderer.begin(3, DefaultVertexFormats.POSITION_COLOR)
            worldrenderer.pos(event.getX(), event.getY() + event.getEntity().getEyeHeight(), event.getZ()).color(0, 0, 255, 255)
                .endVertex()
            worldrenderer.pos(event.getX() + look.xCoord * 2,
                event.getY() + event.getEntity().getEyeHeight() + look.yCoord * 2, event.getZ() + look.zCoord * 2)
                .color(lookVectorColor.getRed(), lookVectorColor.getGreen(), lookVectorColor.getBlue(), (alphaSetting.getValue() * 255).toInt()).endVertex()
            tessellator.draw()
        }

        GlStateManager.enableTexture2D()
        GlStateManager.enableLighting()
        GlStateManager.enableCull()
        GlStateManager.disableBlend()
        GlStateManager.depthMask(true)
    }

    override fun onEnable() {
        super.onEnable()

        if (mc.getRenderManager() != null) {
            mc.getRenderManager().setDebugBoundingBox(true)
        }
    }

    override fun onDisable() {
        super.onDisable()

        if (mc.getRenderManager() != null) {
            mc.getRenderManager().setDebugBoundingBox(false)
        }
    }
}
