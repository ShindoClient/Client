package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.init.Blocks
import com.shindoclient.events.impl.EventRender3D
import net.minecraft.util.BlockPos
import net.minecraft.entity.EntityLivingBase
import com.shindoclient.injection.interfaces.IMixinRenderManager
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.impl.EventLoadWorld
import net.minecraft.util.EnumParticleTypes
import net.minecraft.entity.effect.EntityLightningBolt
import net.minecraft.client.audio.PositionedSoundRecord
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import net.minecraft.block.Block
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.util.ArrayList
import java.util.Arrays
import java.util.Random
import kotlin.math.abs
import kotlin.math.max

class KillEffectsMod : Mod(Icons.MATH_FORMULA_24, TranslateText.KILL_EFFECTS, TranslateText.KILL_EFFECTS_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val trackedEntities = ArrayList<EntityLivingBase>()
    private var entityID = 0
    private val physicsParticles: ArrayList<PhysicsParticle> = ArrayList<PhysicsParticle>()

    private val soundSetting = BooleanSetting(TranslateText.SOUND, this, true)
    private val effectSetting = ComboSetting(TranslateText.EFFECT, this, TranslateText.BLOOD, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.LIGHTING), Option(TranslateText.FLAMES), Option(TranslateText.CLOUD), Option(TranslateText.BLOOD), Option(TranslateText.PHYSICS))))

    private val multiplierSetting = NumberSetting(TranslateText.MULTIPLIER, this, 1.0, 1.0, 10.0, true)

    @EventTarget fun onUpdate(event: EventUpdate?) {
        for (obj in mc.theWorld.loadedEntityList) {
            if (obj is EntityLivingBase && obj !== mc.thePlayer) {
                val entity = obj
                if (!trackedEntities.contains(entity)) {
                    trackedEntities.add(entity)
                }
            }
        }

        val toRemove = ArrayList<EntityLivingBase?>()
        for (entity in trackedEntities) {
            if (entity.deathTime == 1) {
                spawnKillEffect(entity)
                toRemove.add(entity)
            }
        }
        trackedEntities.removeAll(toRemove)
    }

    private fun spawnKillEffect(target: EntityLivingBase) {
        if (mc.thePlayer.ticksExisted > 10) {
            val option = effectSetting.getOption()

            if (option.getTranslate() == TranslateText.LIGHTING) {
                val entityLightningBolt = EntityLightningBolt(mc.theWorld, target.posX, target.posY, target.posZ)
                mc.theWorld.addEntityToWorld(entityID--, entityLightningBolt)

                if (soundSetting.isToggled()) {
                    mc.getSoundHandler()
                        .playSound(PositionedSoundRecord.create(ResourceLocation("ambient.weather.thunder"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
                }
            } else if (option.getTranslate() == TranslateText.FLAMES) {
                for (i in 0..<multiplierSetting.getValueInt()) {
                    mc.effectRenderer.emitParticleAtEntity(target, EnumParticleTypes.FLAME)
                }

                if (soundSetting.isToggled()) {
                    mc.getSoundHandler()
                        .playSound(PositionedSoundRecord.create(ResourceLocation("item.fireCharge.use"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
                }
            } else if (option.getTranslate() == TranslateText.CLOUD) {
                for (i in 0..<multiplierSetting.getValueInt()) {
                    mc.effectRenderer.emitParticleAtEntity(target, EnumParticleTypes.CLOUD)
                }

                if (soundSetting.isToggled()) {
                    mc.getSoundHandler()
                        .playSound(PositionedSoundRecord.create(ResourceLocation("fireworks.twinkle"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
                }
            } else if (option.getTranslate() == TranslateText.BLOOD) {
                for (i in 0..49) {
                    mc.theWorld.spawnParticle(EnumParticleTypes.BLOCK_CRACK, target.posX, target.posY + target.height - 0.75, target.posZ, 0.0, 0.0, 0.0, Block.getStateId(Blocks.redstone_block.getDefaultState()))
                }

                if (soundSetting.isToggled()) {
                    mc.getSoundHandler()
                        .playSound(PositionedSoundRecord(ResourceLocation("dig.stone"), 4.0f, 1.2f, (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
                }
            } else if (option.getTranslate() == TranslateText.PHYSICS) {
                val random = Random()
                val particleCount = multiplierSetting.getValueInt() * 10

                for (i in 0..<particleCount) {
                    val offsetX = (random.nextDouble() - 0.5) * 0.5
                    val offsetY = (random.nextDouble() - 0.5) * 0.5 + target.height / 2
                    val offsetZ = (random.nextDouble() - 0.5) * 0.5

                    val velocityX = (random.nextDouble() - 0.5) * 0.3
                    val velocityY = random.nextDouble() * 0.4 + 0.1
                    val velocityZ = (random.nextDouble() - 0.5) * 0.3

                    physicsParticles.add(PhysicsParticle(
                        target.posX + offsetX,
                        target.posY + offsetY,
                        target.posZ + offsetZ,
                        velocityX,
                        velocityY,
                        velocityZ
                    ))
                }

                if (soundSetting.isToggled()) {
                    mc.getSoundHandler()
                        .playSound(PositionedSoundRecord(ResourceLocation("dig.stone"), 2.0f, 0.8f, (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
                }
            }
        }
    }

    @EventTarget fun onLoadWorld(event: EventLoadWorld?) {
        entityID = 0
        physicsParticles.clear()
        trackedEntities.clear()
    }

    @EventTarget fun onTick(event: EventTick?) {
        for (particle in ArrayList<PhysicsParticle>(physicsParticles)) {
            particle.update()

            if (particle.age > 100 || particle.posY < 0) {
                physicsParticles.remove(particle)
            }
        }
    }

    @EventTarget fun onRender3D(event: EventRender3D) {
        for (particle in physicsParticles) {
            particle.render(event.getPartialTicks())
        }
    }

    private inner class PhysicsParticle(private var posX: Double, private var posY: Double, private var posZ: Double, vx: Double, vy: Double, vz: Double) {
        private var prevPosX: Double
        private var prevPosY: Double
        private var prevPosZ: Double
        private var velocityX: Double
        private var velocityY: Double
        private var velocityZ: Double
        private var age: Int
        private val size = 0.05

        init {
            this.prevPosX = posX
            this.prevPosY = posY
            this.prevPosZ = posZ
            this.velocityX = vx
            this.velocityY = vy
            this.velocityZ = vz
            this.age = 0
        }

        fun update() {
            age++

            prevPosX = posX
            prevPosY = posY
            prevPosZ = posZ

            velocityY -= GRAVITY

            posX += velocityX
            posY += velocityY
            posZ += velocityZ

            velocityX *= FRICTION
            velocityZ *= FRICTION

            val blockPos = BlockPos(posX, posY - size, posZ)
            val blockBelow = mc.theWorld.getBlockState(blockPos).getBlock()

            if (blockBelow !== Blocks.air && posY - posY.toInt() < size) {
                posY = posY.toInt() + size
                velocityY = -velocityY * BOUNCE_DAMPING

                if (abs(velocityY) < 0.01) {
                    velocityY = 0.0
                    velocityX *= 0.8
                    velocityZ *= 0.8
                }
            }

            val blockPosX = BlockPos(posX, posY, posZ)
            val blockAtX = mc.theWorld.getBlockState(blockPosX).getBlock()
            if (blockAtX !== Blocks.air) {
                velocityX = -velocityX * BOUNCE_DAMPING
                posX -= velocityX * 2
            }

            val blockPosZ = BlockPos(posX, posY, posZ)
            val blockAtZ = mc.theWorld.getBlockState(blockPosZ).getBlock()
            if (blockAtZ !== Blocks.air) {
                velocityZ = -velocityZ * BOUNCE_DAMPING
                posZ -= velocityZ * 2
            }
        }

        fun render(partialTicks: Float) {
            val interpX = prevPosX + (posX - prevPosX) * partialTicks
            val interpY = prevPosY + (posY - prevPosY) * partialTicks
            val interpZ = prevPosZ + (posZ - prevPosZ) * partialTicks

            val renderX = interpX - (mc.getRenderManager() as IMixinRenderManager).getRenderPosX()
            val renderY = interpY - (mc.getRenderManager() as IMixinRenderManager).getRenderPosY()
            val renderZ = interpZ - (mc.getRenderManager() as IMixinRenderManager).getRenderPosZ()

            val color: Color = Shindo.Companion.getInstance().getColorManager().getCurrentColor().getColor1()

            GlStateManager.pushMatrix()
            GlStateManager.translate(renderX, renderY, renderZ)
            GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f)
            GlStateManager.rotate(mc.getRenderManager().playerViewX, 1.0f, 0.0f, 0.0f)

            GlStateManager.disableLighting()
            GlStateManager.enableBlend()
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
            GlStateManager.disableCull()

            val alpha = max(0f, 1 - (age / 50f))

            val tessellator = Tessellator.getInstance()
            val worldrenderer = tessellator.getWorldRenderer()

            GlStateManager.color(color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, alpha)

            val size = (this.size * alpha).toFloat()

            mc.getTextureManager().bindTexture(ResourceLocation("shindo/circle.png"))
            worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX)
            worldrenderer.pos(-size.toDouble(), -size.toDouble(), 0.0).tex(0.0, 0.0).endVertex()
            worldrenderer.pos(-size.toDouble(), size.toDouble(), 0.0).tex(0.0, 1.0).endVertex()
            worldrenderer.pos(size.toDouble(), size.toDouble(), 0.0).tex(1.0, 1.0).endVertex()
            worldrenderer.pos(size.toDouble(), -size.toDouble(), 0.0).tex(1.0, 0.0).endVertex()
            tessellator.draw()

            GlStateManager.enableLighting()
            GlStateManager.disableBlend()
            GlStateManager.enableCull()
            GlStateManager.popMatrix()
        }

        companion object {
            private const val GRAVITY = 0.03
            private const val BOUNCE_DAMPING = 0.6
            private const val FRICTION = 0.98
        }
    }
}
