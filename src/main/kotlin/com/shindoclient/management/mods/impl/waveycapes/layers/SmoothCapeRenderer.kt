package com.shindoclient.management.mods.impl.waveycapes.layers

import com.shindoclient.management.language.TranslateText
import net.minecraft.util.MathHelper
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.WorldRenderer
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.client.entity.AbstractClientPlayer
import com.shindoclient.injection.interfaces.IMixinEntityPlayer
import com.shindoclient.management.mods.impl.WaveyCapesMod
import com.shindoclient.utils.vector.PoseStack
import com.shindoclient.utils.MathUtils
import com.shindoclient.utils.vector.Matrix4f
import com.shindoclient.utils.vector.Vector3f
import com.shindoclient.utils.vector.Vector4f
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class SmoothCapeRenderer {
    fun renderSmoothCape(layer: CustomCapeRenderLayer, abstractClientPlayer: AbstractClientPlayer, delta: Float) {
        val worldrenderer = Tessellator.getInstance().getWorldRenderer()
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL)
        val poseStack = PoseStack()
        poseStack.pushPose()

        var oldPositionMatrix: Matrix4f? = null
        for (part in 0..<CustomCapeRenderLayer.Companion.partCount) {
            modifyPoseStack(layer, poseStack, abstractClientPlayer, delta, part)

            if (oldPositionMatrix == null) {
                oldPositionMatrix = poseStack.last().pose()
            }

            if (part == 0) {
                addTopVertex(worldrenderer, poseStack.last().pose(), oldPositionMatrix,
                    0.3f,
                    0f,
                    0f,
                    -0.3f,
                    0f,
                    -0.06f, part)
            }

            if (part == CustomCapeRenderLayer.Companion.partCount - 1) {
                addBottomVertex(worldrenderer, poseStack.last().pose(), poseStack.last().pose(),
                    0.3f,
                    (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                    0f,
                    -0.3f,
                    (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                    -0.06f, part)
            }

            addLeftVertex(worldrenderer, poseStack.last().pose(), oldPositionMatrix,
                -0.3f,
                (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                0f,
                -0.3f,
                part * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                -0.06f, part)

            addRightVertex(worldrenderer, poseStack.last().pose(), oldPositionMatrix,
                0.3f,
                (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                0f,
                0.3f,
                part * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                -0.06f, part)

            addBackVertex(worldrenderer, poseStack.last().pose(), oldPositionMatrix,
                0.3f,
                (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                -0.06f,
                -0.3f,
                part * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                -0.06f, part)

            addFrontVertex(worldrenderer, oldPositionMatrix, poseStack.last().pose(),
                0.3f,
                (part + 1) * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                0f,
                -0.3f,
                part * (0.96f / CustomCapeRenderLayer.Companion.partCount),
                0f, part)

            oldPositionMatrix = poseStack.last().pose()
            poseStack.popPose()
        }
        Tessellator.getInstance().draw()
    }

    fun modifyPoseStack(layer: CustomCapeRenderLayer, poseStack: PoseStack, abstractClientPlayer: AbstractClientPlayer, h: Float, part: Int) {
        val mod: WaveyCapesMod = WaveyCapesMod.Companion.getInstance()

        if (mod.getMovementSetting().getOption().getTranslate() == TranslateText.BASIC) {
            modifyPoseStackSimulation(layer, poseStack, abstractClientPlayer, h, part)
            return
        }

        modifyPoseStackVanilla(layer, poseStack, abstractClientPlayer, h, part)
    }

    private fun modifyPoseStackSimulation(
        layer: CustomCapeRenderLayer,
        poseStack: PoseStack,
        abstractClientPlayer: AbstractClientPlayer,
        delta: Float,
        part: Int
    ) {
        val simulation = (abstractClientPlayer as IMixinEntityPlayer).getSimulation()
        poseStack.pushPose()
        poseStack.translate(0.0, 0.0, 0.125)

        var z = simulation.points.get(part).getLerpX(delta) - simulation.points.get(0).getLerpX(delta)

        if (z > 0) {
            z = 0f
        }

        val y = simulation.points.get(0).getLerpY(delta) - part - simulation.points.get(part).getLerpY(delta)

        val sidewaysRotationOffset = 0f
        var partRotation = -atan2(y.toDouble(), z.toDouble()).toFloat()
        partRotation = max(partRotation, 0f)
        if (partRotation != 0f) partRotation = (Math.PI - partRotation).toFloat()
        partRotation *= 57.2958.toFloat()
        partRotation *= 2f

        var height = 0f

        if (abstractClientPlayer.isSneaking()) {
            height += 25.0f
            poseStack.translate(0.0, 0.15, 0.0)
        }

        val naturalWindSwing = layer.getNatrualWindSwing(part)

        poseStack.mulPose(Vector3f.Companion.XP.rotationDegrees(6.0f + height + naturalWindSwing))
        poseStack.mulPose(Vector3f.Companion.ZP.rotationDegrees(sidewaysRotationOffset / 2.0f))
        poseStack.mulPose(Vector3f.Companion.YP.rotationDegrees(180.0f - sidewaysRotationOffset / 2.0f))
        poseStack.translate(0.0, (y / CustomCapeRenderLayer.Companion.partCount).toDouble(), (z / CustomCapeRenderLayer.Companion.partCount).toDouble())
        poseStack.translate(0.0, (0.48 / 16), -(0.48 / 16))
        poseStack.translate(0.0, (part * 1f / CustomCapeRenderLayer.Companion.partCount).toDouble(), (part * (0) / CustomCapeRenderLayer.Companion.partCount).toDouble())
        poseStack.mulPose(Vector3f.Companion.XP.rotationDegrees(-partRotation))
        poseStack.translate(0.0, (-part * 1f / CustomCapeRenderLayer.Companion.partCount).toDouble(), (-part * (0) / CustomCapeRenderLayer.Companion.partCount).toDouble())
        poseStack.translate(0.0, -(0.48 / 16), (0.48 / 16))
    }

    private fun modifyPoseStackVanilla(layer: CustomCapeRenderLayer, poseStack: PoseStack, abstractClientPlayer: AbstractClientPlayer, h: Float, part: Int) {
        poseStack.pushPose()
        poseStack.translate(0.0, 0.0, 0.125)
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
        var swing: Float = (d * o + m * p).toFloat() * easeOutSine(1.0f / CustomCapeRenderLayer.Companion.partCount * part) * 100
        swing = MathHelper.clamp_float(swing, 0.0f, 150.0f * easeOutSine(1f / CustomCapeRenderLayer.Companion.partCount * part))
        var sidewaysRotationOffset = (d * p - m * o).toFloat() * 100.0f
        sidewaysRotationOffset = MathHelper.clamp_float(sidewaysRotationOffset, -20.0f, 20.0f)
        val t = MathUtils.lerp(h, abstractClientPlayer.prevCameraYaw, abstractClientPlayer.cameraYaw)
        height += (sin((MathUtils.lerp(h, abstractClientPlayer.prevDistanceWalkedModified, abstractClientPlayer.distanceWalkedModified) * 6.0f).toDouble()) * 32.0f * t).toFloat()
        if (abstractClientPlayer.isSneaking()) {
            height += 25.0f
            poseStack.translate(0.0, 0.15, 0.0)
        }

        val naturalWindSwing = layer.getNatrualWindSwing(part)

        poseStack.mulPose(Vector3f.Companion.XP.rotationDegrees(6.0f + swing / 2.0f + height + naturalWindSwing))
        poseStack.mulPose(Vector3f.Companion.ZP.rotationDegrees(sidewaysRotationOffset / 2.0f))
        poseStack.mulPose(Vector3f.Companion.YP.rotationDegrees(180.0f - sidewaysRotationOffset / 2.0f))
    }

    companion object {
        private fun addBackVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var matrix = matrix
            var oldMatrix = oldMatrix
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float
            val k: Matrix4f?
            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i

                k = matrix
                matrix = oldMatrix
                oldMatrix = k
            }

            val minU = .015625f
            val maxU = .171875f

            var minV = .03125f
            var maxV = .53125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, oldMatrix, x1, y2, z1).tex(maxU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z1).tex(minU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y1, z2).tex(minU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x1, y1, z2).tex(maxU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
        }

        private fun addFrontVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var matrix = matrix
            var oldMatrix = oldMatrix
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float
            val k: Matrix4f?
            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i

                k = matrix
                matrix = oldMatrix
                oldMatrix = k
            }

            val minU = .1875f
            val maxU = .34375f

            var minV = .03125f
            var maxV = .53125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, oldMatrix, x1, y1, z1).tex(maxU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y1, z1).tex(minU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y2, z2).tex(minU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x1, y2, z2).tex(maxU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
        }

        private fun addLeftVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float

            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i
            }

            val minU = 0f
            val maxU = .015625f

            var minV = .03125f
            var maxV = .53125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, matrix, x2, y1, z1).tex(maxU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y1, z2).tex(minU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z2).tex(minU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z1).tex(maxU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
        }

        private fun addRightVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float
            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i
            }

            val minU = .171875f
            val maxU = .1875f

            var minV = .03125f
            var maxV = .53125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, matrix, x2, y1, z2).tex(minU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y1, z1).tex(maxU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z1).tex(maxU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z2).tex(minU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
        }

        private fun addBottomVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float
            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i
            }

            val minU = .171875f
            val maxU = .328125f

            var minV = 0f
            var maxV = .03125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, oldMatrix, x1, y2, z2).tex(maxU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z2).tex(minU.toDouble(), minV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y1, z1).tex(minU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
            vertex(worldrenderer, matrix, x1, y1, z1).tex(maxU.toDouble(), maxV.toDouble()).normal(1f, 0f, 0f).endVertex()
        }

        private fun vertex(worldrenderer: WorldRenderer, matrix4f: Matrix4f?, f: Float, g: Float, h: Float): WorldRenderer {
            val vector4f = Vector4f(f, g, h, 1.0f)
            vector4f.transform(matrix4f)
            worldrenderer.pos(vector4f.x().toDouble(), vector4f.y().toDouble(), vector4f.z().toDouble())
            return worldrenderer
        }

        private fun addTopVertex(
            worldrenderer: WorldRenderer,
            matrix: Matrix4f?,
            oldMatrix: Matrix4f?,
            x1: Float,
            y1: Float,
            z1: Float,
            x2: Float,
            y2: Float,
            z2: Float,
            part: Int
        ) {
            var x1 = x1
            var y1 = y1
            var x2 = x2
            var y2 = y2
            var i: Float
            if (x1 < x2) {
                i = x1
                x1 = x2
                x2 = i
            }

            if (y1 < y2) {
                i = y1
                y1 = y2
                y2 = i
            }

            val minU = .015625f
            val maxU = .171875f

            var minV = 0f
            var maxV = .03125f

            val deltaV = maxV - minV
            val vPerPart: Float = deltaV / CustomCapeRenderLayer.Companion.partCount
            maxV = minV + (vPerPart * (part + 1))
            minV = minV + (vPerPart * part)

            vertex(worldrenderer, oldMatrix, x1, y2, z1).tex(maxU.toDouble(), maxV.toDouble()).normal(0f, 1f, 0f).endVertex()
            vertex(worldrenderer, oldMatrix, x2, y2, z1).tex(minU.toDouble(), maxV.toDouble()).normal(0f, 1f, 0f).endVertex()
            vertex(worldrenderer, matrix, x2, y1, z2).tex(minU.toDouble(), minV.toDouble()).normal(0f, 1f, 0f).endVertex()
            vertex(worldrenderer, matrix, x1, y1, z2).tex(maxU.toDouble(), minV.toDouble()).normal(0f, 1f, 0f).endVertex()
        }

        private fun easeOutSine(x: Float): Float {
            return sin((x * Math.PI) / 2f).toFloat()
        }
    }
}