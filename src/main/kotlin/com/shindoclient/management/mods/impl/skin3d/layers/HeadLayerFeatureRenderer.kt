package com.shindoclient.management.mods.impl.skin3d.layers

import com.google.common.collect.Sets
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.entity.AbstractClientPlayer
import com.shindoclient.utils.SkinUtils
import com.shindoclient.injection.interfaces.IMixinEntityPlayer
import net.minecraft.client.renderer.entity.RenderPlayer
import net.minecraft.client.renderer.entity.layers.LayerRenderer
import com.shindoclient.management.mods.impl.Skin3DMod
import com.shindoclient.injection.interfaces.IMixinRenderPlayer
import net.minecraft.init.Items
import net.minecraft.item.Item

class HeadLayerFeatureRenderer(private val playerRenderer: RenderPlayer) : LayerRenderer<AbstractClientPlayer?> {
    private val hideHeadLayers: MutableSet<Item?> = Sets.newHashSet<Item?>(Items.skull)
    private val thinArms: Boolean

    init {
        thinArms = (playerRenderer as IMixinRenderPlayer).hasThinArms()
    }

    override fun doRenderLayer(
        player: AbstractClientPlayer,
        paramFloat1: Float,
        paramFloat2: Float,
        paramFloat3: Float,
        deltaTick: Float,
        paramFloat5: Float,
        paramFloat6: Float,
        paramFloat7: Float
    ) {
        if (!player.hasSkin() || player.isInvisible()) {
            return
        }

        if (mc.thePlayer.getPositionVector().squareDistanceTo(player.getPositionVector()) > Skin3DMod.Companion.getInstance()
                .getRenderDistanceLOD() * Skin3DMod.Companion.getInstance().getRenderDistanceLOD()
        ) {
            return
        }

        val itemStack = player.getEquipmentInSlot(1)

        if (itemStack != null && hideHeadLayers.contains(itemStack.getItem())) {
            return
        }

        val settings = player as IMixinEntityPlayer

        if (settings.getHeadLayers() == null && !setupModel(player, settings)) {
            return
        }

        renderCustomHelmet(settings, player, deltaTick)
    }

    private fun setupModel(abstractClientPlayerEntity: AbstractClientPlayer, settings: IMixinEntityPlayer): Boolean {
        if (!SkinUtils.hasCustomSkin(abstractClientPlayerEntity)) {
            return false
        }

        SkinUtils.setup3dLayers(abstractClientPlayerEntity, settings, thinArms, null)

        return true
    }

    fun renderCustomHelmet(settings: IMixinEntityPlayer, abstractClientPlayer: AbstractClientPlayer, deltaTick: Float) {
        if (settings.getHeadLayers() == null) {
            return
        }

        if (playerRenderer.getMainModel().bipedHead.isHidden) {
            return
        }

        val voxelSize: Float = Skin3DMod.Companion.getInstance().getHeadVoxelSize()

        GlStateManager.pushMatrix()

        if (abstractClientPlayer.isSneaking()) {
            GlStateManager.translate(0.0f, 0.2f, 0.0f)
        }

        playerRenderer.getMainModel().bipedHead.postRender(0.0625f)
        GlStateManager.scale(0.0625, 0.0625, 0.0625)
        GlStateManager.scale(voxelSize, voxelSize, voxelSize)

        val tintRed = abstractClientPlayer.hurtTime > 0 || abstractClientPlayer.deathTime > 0
        settings.getHeadLayers().render(tintRed)
        GlStateManager.popMatrix()
    }

    override fun shouldCombineTextures(): Boolean {
        return false
    }

    companion object {
        private val mc: Minecraft = Minecraft.getMinecraft()
    }
}