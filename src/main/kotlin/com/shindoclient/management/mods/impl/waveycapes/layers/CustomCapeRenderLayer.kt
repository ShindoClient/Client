package com.shindoclient.management.mods.impl.waveycapes.layers

import com.shindoclient.management.language.TranslateText
import net.minecraft.util.MathHelper
import com.shindoclient.management.mods.settings.impl.ComboSetting
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.entity.AbstractClientPlayer
import com.shindoclient.injection.interfaces.IMixinEntityPlayer
import net.minecraft.client.renderer.entity.RenderPlayer
import net.minecraft.client.renderer.entity.layers.LayerRenderer
import net.minecraft.entity.player.EnumPlayerModelParts
import net.minecraft.client.model.ModelRenderer
import com.shindoclient.management.mods.impl.WaveyCapesMod
import com.shindoclient.utils.MathUtils
import net.minecraft.client.model.ModelBase
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class CustomCapeRenderLayer(private val playerRenderer: RenderPlayer, model: ModelBase) : LayerRenderer<AbstractClientPlayer?> {
    private var customCape: Array<ModelRenderer> = arrayOfNulls<ModelRenderer>(partCount)
    private val smoothCapeRenderer = SmoothCapeRenderer()

    init {
        buildMesh(model)
    }

    private fun buildMesh(model: ModelBase) {
        customCape = arrayOfNulls<ModelRenderer>(partCount)
        for (i in 0..<partCount) {
            val base = ModelRenderer(model, 0, i)
            base.setTextureSize(64, 32)
            this.customCape[i] = base.addBox(-5.0f, i.toFloat(), -1.0f, 10, 1, 1)
        }
    }

    override fun doRenderLayer(
        abstractClientPlayer: AbstractClientPlayer,
        paramFloat1: Float,
        paramFloat2: Float,
        deltaTick: Float,
        animationTick: Float,
        paramFloat5: Float,
        paramFloat6: Float,
        paramFloat7: Float
    ) {
        val mod: WaveyCapesMod = WaveyCapesMod.Companion.getInstance()
        val movementSetting = mod.getMovementSetting()
        val styleSetting = mod.getStyleSetting()

        if (abstractClientPlayer.isInvisible() || !mod.isToggled()) {
            return
        }

        if (!abstractClientPlayer.hasPlayerInfo() || abstractClientPlayer.isInvisible()
            || !abstractClientPlayer.isWearing(EnumPlayerModelParts.CAPE) || abstractClientPlayer.getLocationCape() == null
        ) {
            return
        }

        if (movementSetting.getOption().getTranslate() == TranslateText.BASIC) {
            val holder = abstractClientPlayer as IMixinEntityPlayer
            holder.updateSimulation(abstractClientPlayer, partCount)
        }

        this.playerRenderer.bindTexture(abstractClientPlayer.getLocationCape())

        if (styleSetting.getOption().getTranslate() == TranslateText.SMOOTH) {
            smoothCapeRenderer.renderSmoothCape(this, abstractClientPlayer, deltaTick)
        } else {
            val parts = customCape
            for (part in 0..<partCount) {
                val model: ModelRenderer? = parts[part]
                GlStateManager.pushMatrix()
                modifyPoseStack(abstractClientPlayer, deltaTick, part)
                model!!.render(0.0625f)
                GlStateManager.popMatrix()
            }
        }
    }

    private fun modifyPoseStack(abstractClientPlayer: AbstractClientPlayer, h: Float, part: Int) {
        val mod: WaveyCapesMod = WaveyCapesMod.Companion.getInstance()
        val movementSetting = mod.getMovementSetting()

        if (movementSetting.getOption().getTranslate() == TranslateText.BASIC) {
            modifyPoseStackSimulation(abstractClientPlayer, h, part)
            return
        }

        modifyPoseStackVanilla(abstractClientPlayer, h, part)
    }

    private fun modifyPoseStackSimulation(abstractClientPlayer: AbstractClientPlayer, delta: Float, part: Int) {
        val simulation = (abstractClientPlayer as IMixinEntityPlayer).getSimulation()
        GlStateManager.translate(0.0, 0.0, 0.125)

        var z = simulation.points.get(part).getLerpX(delta) - simulation.points.get(0).getLerpX(delta)

        if (z > 0) {
            z = 0f
        }

        val y = simulation.points.get(0).getLerpY(delta) - part - simulation.points.get(part).getLerpY(delta)

        val sidewaysRotationOffset = 0f
        var partRotation = -atan2(y.toDouble(), z.toDouble()).toFloat()
        partRotation = max(partRotation, 0f)

        if (partRotation != 0f) {
            partRotation = (Math.PI - partRotation).toFloat()
        }

        partRotation *= 57.2958.toFloat()
        partRotation *= 2f

        var height = 0f

        if (abstractClientPlayer.isSneaking()) {
            height += 25.0f
            GlStateManager.translate(0f, 0.15f, 0f)
        }

        val naturalWindSwing = getNatrualWindSwing(part)

        GlStateManager.rotate(6.0f + height + naturalWindSwing, 1.0f, 0.0f, 0.0f)
        GlStateManager.rotate(sidewaysRotationOffset / 2.0f, 0.0f, 0.0f, 1.0f)
        GlStateManager.rotate(-sidewaysRotationOffset / 2.0f, 0.0f, 1.0f, 0.0f)
        GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f)
        GlStateManager.translate(0f, y / partCount, z / partCount)
        GlStateManager.translate(0.0,  /*-offset*/+(0.48 / 16), -(0.48 / 16))
        GlStateManager.translate(0f, part * 1f / partCount, (part * (0) / partCount).toFloat())
        GlStateManager.translate(0f, -part * 1f / partCount, (-part * (0) / partCount).toFloat())
        GlStateManager.translate(0.0, -(0.48 / 16), (0.48 / 16))
    }

    fun modifyPoseStackVanilla(abstractClientPlayer: AbstractClientPlayer, h: Float, part: Int) {
        GlStateManager.translate(0.0, 0.0, 0.125)
        val d = (MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevChasingPosX, abstractClientPlayer.chasingPosX)
                - MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevPosX, abstractClientPlayer.posX))
        val e = (MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevChasingPosY, abstractClientPlayer.chasingPosY)
                - MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevPosY, abstractClientPlayer.posY))
        val m = (MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevChasingPosZ, abstractClientPlayer.chasingPosZ)
                - MathUtils.lerp(h.toDouble(), abstractClientPlayer.prevPosZ, abstractClientPlayer.posZ))
        val n = abstractClientPlayer.prevRenderYawOffset + abstractClientPlayer.renderYawOffset - abstractClientPlayer.prevRenderYawOffset
        val o = sin((n * 0.017453292f).toDouble())
        val p = -cos((n * 0.017453292f).toDouble())
        var height = e.toFloat() * 10.0f
        height = MathHelper.clamp_float(height, -6.0f, 32.0f)
        var swing: Float = (d * o + m * p).toFloat() * easeOutSine(1.0f / partCount * part) * 100
        swing = MathHelper.clamp_float(swing, 0.0f, 150.0f * easeOutSine(1f / partCount * part))
        var sidewaysRotationOffset = (d * p - m * o).toFloat() * 100.0f
        sidewaysRotationOffset = MathHelper.clamp_float(sidewaysRotationOffset, -20.0f, 20.0f)
        val t = MathUtils.lerp(h, abstractClientPlayer.prevCameraYaw, abstractClientPlayer.cameraYaw)
        height += (sin((MathUtils.lerp(h, abstractClientPlayer.prevDistanceWalkedModified, abstractClientPlayer.distanceWalkedModified) * 6.0f).toDouble()) * 32.0f * t).toFloat()

        if (abstractClientPlayer.isSneaking()) {
            height += 25.0f
            GlStateManager.translate(0f, 0.15f, 0f)
        }

        val naturalWindSwing = getNatrualWindSwing(part)

        GlStateManager.rotate(6.0f + swing / 2.0f + height + naturalWindSwing, 1.0f, 0.0f, 0.0f)
        GlStateManager.rotate(sidewaysRotationOffset / 2.0f, 0.0f, 0.0f, 1.0f)
        GlStateManager.rotate(-sidewaysRotationOffset / 2.0f, 0.0f, 1.0f, 0.0f)
        GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f)
    }

    fun getNatrualWindSwing(part: Int): Float {
        val modeSetting: ComboSetting = WaveyCapesMod.Companion.getInstance().getModeSetting()

        if (modeSetting.getOption().getTranslate() == TranslateText.WAVES) {
            val highlightedPart = (System.currentTimeMillis() / 3) % 360
            val relativePart: Float = (part + 1).toFloat() / partCount

            return (sin(Math.toRadians(((relativePart) * 360 - (highlightedPart)).toDouble())) * 3).toFloat()
        }

        return 0f
    }

    override fun shouldCombineTextures(): Boolean {
        return false
    }

    companion object {
        const val partCount: Int = 16
        private fun easeOutSine(x: Float): Float {
            return sin((x * Math.PI) / 2f).toFloat()
        }
    }
}