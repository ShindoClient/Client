package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventLoadWorld
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.injection.interfaces.IMixinRenderManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.block.Block
import net.minecraft.client.audio.PositionedSoundRecord
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.effect.EntityLightningBolt
import net.minecraft.init.Blocks
import net.minecraft.util.BlockPos
import net.minecraft.util.EnumParticleTypes
import net.minecraft.util.ResourceLocation
import org.lwjgl.opengl.GL11
import java.awt.Color
import java.util.*
import kotlin.math.abs
import kotlin.math.max

class KillEffectsMod: Mod(Lucide.Sparkles, TranslateText.KILL_EFFECTS, TranslateText.KILL_EFFECTS_DESCRIPTION, ModCategory.RENDER, "", false) {

	private val CIRCLE_TEXTURE = ResourceLocation("shindo/circle.png")

	private val trackedEntities = ArrayList<EntityLivingBase>()
	private var entityID = 0
	private val physicsParticles: ArrayList<PhysicsParticle> = ArrayList<PhysicsParticle>()

	private val soundSetting = BooleanSetting(TranslateText.SOUND, this, true)
	private val effectSetting = ComboSetting(TranslateText.EFFECT, this, TranslateText.BLOOD, arrayListOf(Option(TranslateText.LIGHTING), Option(TranslateText.FLAMES), Option(TranslateText.CLOUD), Option(TranslateText.BLOOD), Option(TranslateText.PHYSICS)))
	private val multiplierSetting = NumberSetting(TranslateText.MULTIPLIER, this, 1.0, 1.0, 10.0, true)

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		for (obj in mc.theWorld.loadedEntityList) {
			if (obj is EntityLivingBase && obj !== mc.thePlayer) {
				if (!trackedEntities.contains(obj)) {
					trackedEntities.add(obj)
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
		trackedEntities.removeAll(toRemove.toSet())
	}

	private fun spawnKillEffect(target: EntityLivingBase) {
		if (mc.thePlayer.ticksExisted > 10) {
			val option = effectSetting.getOption()

			if (option.getTranslate() == TranslateText.LIGHTING) {
				val entityLightningBolt = EntityLightningBolt(mc.theWorld, target.posX, target.posY, target.posZ)
				mc.theWorld.addEntityToWorld(entityID--, entityLightningBolt)

				if (soundSetting.isToggled()) {
					mc.soundHandler.playSound(PositionedSoundRecord.create(ResourceLocation("ambient.weather.thunder"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
				}
			} else if (option.getTranslate() == TranslateText.FLAMES) {
				for (_ in 0..<multiplierSetting.getValueInt()) {
					mc.effectRenderer.emitParticleAtEntity(target, EnumParticleTypes.FLAME)
				}

				if (soundSetting.isToggled()) {
					mc.soundHandler.playSound(PositionedSoundRecord.create(ResourceLocation("item.fireCharge.use"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
				}
			} else if (option.getTranslate() == TranslateText.CLOUD) {
				for (_ in 0..<multiplierSetting.getValueInt()) {
					mc.effectRenderer.emitParticleAtEntity(target, EnumParticleTypes.CLOUD)
				}

				if (soundSetting.isToggled()) {
					mc.soundHandler.playSound(PositionedSoundRecord.create(ResourceLocation("fireworks.twinkle"), (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
				}
			} else if (option.getTranslate() == TranslateText.BLOOD) {
				for (_ in 0..49) {
					mc.theWorld.spawnParticle(EnumParticleTypes.BLOCK_CRACK, target.posX, target.posY + target.height - 0.75, target.posZ, 0.0, 0.0, 0.0, Block.getStateId(Blocks.redstone_block.defaultState))
				}

				if (soundSetting.isToggled()) {
					mc.soundHandler.playSound(PositionedSoundRecord(ResourceLocation("dig.stone"), 4.0f, 1.2f, (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
				}
			} else if (option.getTranslate() == TranslateText.PHYSICS) {
				val random = Random()
				val particleCount = multiplierSetting.getValueInt() * 10

				for (_ in 0..<particleCount) {
					val offsetX = (random.nextDouble() - 0.5) * 0.5
					val offsetY = (random.nextDouble() - 0.5) * 0.5 + target.height / 2
					val offsetZ = (random.nextDouble() - 0.5) * 0.5

					val velocityX = (random.nextDouble() - 0.5) * 0.3
					val velocityY = random.nextDouble() * 0.4 + 0.1
					val velocityZ = (random.nextDouble() - 0.5) * 0.3

					physicsParticles.add(PhysicsParticle(target.posX + offsetX, target.posY + offsetY, target.posZ + offsetZ, velocityX, velocityY, velocityZ))
				}

				if (soundSetting.isToggled()) {
					mc.soundHandler.playSound(PositionedSoundRecord(ResourceLocation("dig.stone"), 2.0f, 0.8f, (target.posX.toFloat()), (target.posY.toFloat()), (target.posZ.toFloat())))
				}
			}
		}
	}

	@EventTarget
	fun onLoadWorld(event: EventLoadWorld?) {
		entityID = 0
		physicsParticles.clear()
		trackedEntities.clear()
	}

	@EventTarget
	fun onTick(event: EventTick?) {
		if (mc.theWorld == null) {
			return
		}
		for (particle in ArrayList(physicsParticles)) {
			particle.update()

			if (particle.age > 100 || particle.posY < 0) {
				physicsParticles.remove(particle)
			}
		}
	}

	@EventTarget
	fun onRender3D(event: EventRender3D) {
		for (particle in physicsParticles) {
			particle.render(event.partialTicks)
		}
	}

	@Suppress("PrivatePropertyName")
	inner class PhysicsParticle {
		internal var posX: Double
		internal var  posY: Double
		internal var  posZ: Double
		internal var prevPosX: Double
		internal var prevPosY: Double
		internal var prevPosZ: Double
		internal var velocityX: Double
		internal var velocityY: Double
		internal var velocityZ: Double
		internal var age: Int
		private val size = 0.05

		private val GRAVITY = 0.03
		private val BOUNCE_DAMPING = 0.6
		private val FRICTION = 0.98

		constructor(x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double) {
			this.posX = x
			this.posY = y
			this.posZ = z
			this.prevPosX = x
			this.prevPosY = y
			this.prevPosZ = z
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

			if (mc.theWorld == null) {
				return
			}

			val blockPos = BlockPos(posX, posY - size, posZ)
			val blockBelow = mc.theWorld.getBlockState(blockPos).block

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
			val blockAtX = mc.theWorld.getBlockState(blockPosX).block
			if (blockAtX !== Blocks.air) {
				velocityX = -velocityX * BOUNCE_DAMPING
				posX -= velocityX * 2
			}

			val blockPosZ = BlockPos(posX, posY, posZ)
			val blockAtZ = mc.theWorld.getBlockState(blockPosZ).block
			if (blockAtZ !== Blocks.air) {
				velocityZ = -velocityZ * BOUNCE_DAMPING
				posZ -= velocityZ * 2
			}
		}

		fun render(partialTicks: Float) {
			val interpX = prevPosX + (posX - prevPosX) * partialTicks
			val interpY = prevPosY + (posY - prevPosY) * partialTicks
			val interpZ = prevPosZ + (posZ - prevPosZ) * partialTicks

			val renderX = interpX - (mc.renderManager as IMixinRenderManager).getRenderPosX()
			val renderY = interpY - (mc.renderManager as IMixinRenderManager).getRenderPosY()
			val renderZ = interpZ - (mc.renderManager as IMixinRenderManager).getRenderPosZ()

			val color: Color = Shindo.getInstance().getColorManager().getCurrentColor().getColor1()

			GlStateManager.pushMatrix()
			GlStateManager.translate(renderX, renderY, renderZ)
			GlStateManager.rotate(-mc.renderManager.playerViewY, 0.0f, 1.0f, 0.0f)
			GlStateManager.rotate(mc.renderManager.playerViewX, 1.0f, 0.0f, 0.0f)

			GlStateManager.disableLighting()
			GlStateManager.enableBlend()
			GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
			GlStateManager.disableCull()

			val alpha = max(0f, 1 - (age / 50f))

			val tessellator = Tessellator.getInstance()
			val worldrenderer = tessellator.worldRenderer

			GlStateManager.color(color.red / 255f, color.green / 255f, color.blue / 255f, alpha)

			val size = (this.size * alpha).toFloat()

			mc.textureManager.bindTexture(CIRCLE_TEXTURE)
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
	}
}
