package com.shindoclient.management.mods.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import com.shindoclient.utils.PlayerUtils
import com.shindoclient.events.impl.EventRenderDamageTint
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.util.ResourceLocation

class DamageTintMod : Mod(Icons.COLOR_FILL_24, TranslateText.DAMAGE_TINT, TranslateText.DAMAGE_TINT_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val shape = ResourceLocation("shindo/shape.png")
    private val animation = SimpleAnimation(0.0f)

    private val healthSetting = NumberSetting(TranslateText.HEALTH, this, 10.0, 5.0, 16.0, true)

    @EventTarget fun onRenderDamageTint(event: EventRenderDamageTint?) {
        val threshold = healthSetting.getValueFloat()

        val sr = ScaledResolution(mc)

        if (PlayerUtils.isCreative() || mc.thePlayer.isSpectator()) {
            return
        }

        animation.setAnimation(if (mc.thePlayer.getHealth() <= threshold) 1.0f else 0.0f, 10.0)

        GlStateManager.pushMatrix()
        GlStateManager.enableBlend()
        GlStateManager.disableDepth()
        GlStateManager.depthMask(false)
        GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0)

        GlStateManager.color(0f, animation.getValue(), animation.getValue(), animation.getValue())
        mc.getTextureManager().bindTexture(shape)
        val tes = Tessellator.getInstance()
        val wr = tes.getWorldRenderer()

        wr.begin(7, DefaultVertexFormats.POSITION_TEX)
        wr.pos(0.0, sr.getScaledHeight_double(), -90.0).tex(0.0, 1.0).endVertex()
        wr.pos(sr.getScaledWidth_double(), sr.getScaledHeight_double(), -90.0).tex(1.0, 1.0).endVertex()
        wr.pos(sr.getScaledWidth_double(), 0.0, -90.0).tex(1.0, 0.0).endVertex()
        wr.pos(0.0, 0.0, -90.0).tex(0.0, 0.0).endVertex()
        tes.draw()

        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
        GlStateManager.depthMask(true)
        GlStateManager.enableDepth()
        GlStateManager.popMatrix()
    }
}
