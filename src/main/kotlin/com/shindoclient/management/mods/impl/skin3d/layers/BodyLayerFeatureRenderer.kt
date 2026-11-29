package com.shindoclient.management.mods.impl.skin3d.layers

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.entity.AbstractClientPlayer
import com.shindoclient.utils.SkinUtils
import com.shindoclient.injection.interfaces.IMixinEntityPlayer
import com.shindoclient.management.mods.impl.skin3d.render.CustomizableModelPart
import net.minecraft.client.renderer.entity.RenderPlayer
import net.minecraft.client.renderer.entity.layers.LayerRenderer
import com.shindoclient.management.mods.impl.Skin3DMod
import com.shindoclient.injection.interfaces.IMixinRenderPlayer
import net.minecraft.entity.player.EnumPlayerModelParts
import net.minecraft.client.model.ModelRenderer
import java.util.ArrayList
import java.util.function.Supplier

class BodyLayerFeatureRenderer(playerRenderer: RenderPlayer) : LayerRenderer<AbstractClientPlayer?> {
    private val thinArms: Boolean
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

        if (mc.theWorld == null) {
            return
        }

        if (mc.thePlayer.getPositionVector().squareDistanceTo(player.getPositionVector()) > Skin3DMod.Companion.getInstance().getRenderDistanceLOD()) {
            return
        }

        val settings = player as IMixinEntityPlayer

        if (settings.getSkinLayers() == null && !setupModel(player, settings)) {
            return
        }

        renderLayers(player, settings.getSkinLayers() as Array<CustomizableModelPart?>?, deltaTick)
    }

    private fun setupModel(abstractClientPlayerEntity: AbstractClientPlayer, settings: IMixinEntityPlayer): Boolean {
        if (!SkinUtils.hasCustomSkin(abstractClientPlayerEntity)) {
            return false
        }

        SkinUtils.setup3dLayers(abstractClientPlayerEntity, settings, thinArms, null)

        return true
    }

    private val bodyLayers: MutableList<Layer> = ArrayList<Layer>()

    init {
        thinArms = (playerRenderer as IMixinRenderPlayer).hasThinArms()
        bodyLayers.add(BodyLayerFeatureRenderer.Layer(0, false, EnumPlayerModelParts.LEFT_PANTS_LEG, Shape.LEGS, Supplier { playerRenderer.getMainModel().bipedLeftLeg }))
        bodyLayers.add(BodyLayerFeatureRenderer.Layer(1, false, EnumPlayerModelParts.RIGHT_PANTS_LEG, Shape.LEGS, Supplier { playerRenderer.getMainModel().bipedRightLeg }))
        bodyLayers.add(BodyLayerFeatureRenderer.Layer(2, false, EnumPlayerModelParts.LEFT_SLEEVE, if (thinArms) Shape.ARMS_SLIM else Shape.ARMS, Supplier { playerRenderer.getMainModel().bipedLeftArm }))
        bodyLayers.add(BodyLayerFeatureRenderer.Layer(3, true, EnumPlayerModelParts.RIGHT_SLEEVE, if (thinArms) Shape.ARMS_SLIM else Shape.ARMS, Supplier { playerRenderer.getMainModel().bipedRightArm }))
        bodyLayers.add(BodyLayerFeatureRenderer.Layer(4, false, EnumPlayerModelParts.JACKET, Shape.BODY, Supplier { playerRenderer.getMainModel().bipedBody }))
    }

    internal inner class Layer(
        var layersId: Int,
        var mirrored: Boolean,
        var modelPart: EnumPlayerModelParts?,
        var shape: Shape,
        var vanillaGetter: Supplier<ModelRenderer?>
    )

    private enum class Shape(private val yOffsetMagicValue: Float) {
        HEAD(0), BODY(0.6f), LEGS(-0.2f), ARMS(0.4f), ARMS_SLIM(0.4f)
    }

    fun renderLayers(abstractClientPlayer: AbstractClientPlayer, layers: Array<CustomizableModelPart?>?, deltaTick: Float) {
        if (layers == null) {
            return
        }

        val pixelScaling: Float = Skin3DMod.Companion.getInstance().getBaseVoxelSize()
        val heightScaling = 1.035f
        var widthScaling: Float = Skin3DMod.Companion.getInstance().getBaseVoxelSize()

        val redTint = abstractClientPlayer.hurtTime > 0 || abstractClientPlayer.deathTime > 0

        for (layer in bodyLayers) {
            if (abstractClientPlayer.isWearing(layer.modelPart) && !layer.vanillaGetter.get()!!.isHidden) {
                GlStateManager.pushMatrix()

                if (abstractClientPlayer.isSneaking()) {
                    GlStateManager.translate(0.0f, 0.2f, 0.0f)
                }

                layer.vanillaGetter.get()!!.postRender(0.0625f)

                if (layer.shape == Shape.ARMS) {
                    layers[layer.layersId]!!.x = 0.998f * 16
                } else if (layer.shape == Shape.ARMS_SLIM) {
                    layers[layer.layersId]!!.x = 0.499f * 16
                }

                if (layer.shape == Shape.BODY) {
                    widthScaling = Skin3DMod.Companion.getInstance().getBodyVoxelWidthSize()
                } else {
                    widthScaling = Skin3DMod.Companion.getInstance().getBaseVoxelSize()
                }

                if (layer.mirrored) {
                    layers[layer.layersId]!!.x *= -1f
                }
                GlStateManager.scale(0.0625, 0.0625, 0.0625)
                GlStateManager.scale(widthScaling, heightScaling, pixelScaling)
                layers[layer.layersId]!!.y = layer.shape.yOffsetMagicValue

                layers[layer.layersId]!!.render(redTint)
                GlStateManager.popMatrix()
            }
        }
    }

    override fun shouldCombineTextures(): Boolean {
        return false
    }

    companion object {
        private val mc: Minecraft = Minecraft.getMinecraft()
    }
}