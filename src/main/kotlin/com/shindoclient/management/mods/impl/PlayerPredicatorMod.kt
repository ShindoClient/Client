package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.injection.interfaces.IMixinS14PacketEntity
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.Render3DUtils
import com.shindoclient.utils.ServerUtils
import com.shindoclient.utils.TargetUtils
import net.minecraft.client.entity.AbstractClientPlayer
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.network.play.server.S14PacketEntity
import net.minecraft.network.play.server.S18PacketEntityTeleport
import org.lwjgl.opengl.GL11

class PlayerPredicatorMod: Mod(Lucide.TrendingUpDown, TranslateText.PLAYER_PREDICATOR, TranslateText.PLAYER_PREDICATOR_DESCRIPTION, ModCategory.WORLD, "", true) {
	private var realTargetPosition: Position = Position(0.0, 0.0, 0.0)
	private var target: AbstractClientPlayer? = null
	private var isActive = false

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		target = TargetUtils.getTarget()

		if (target == null) {
			isActive = true
			return
		}

		if (isActive) {
			realTargetPosition = Position(target!!.posX, target!!.posY, target!!.posZ)
			isActive = false
		}
	}

	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		val packet = event.packet

		if (packet is S14PacketEntity) {
			val s14PacketEntity = packet
			val iS14PacketEntity = s14PacketEntity as IMixinS14PacketEntity
			val entityId = iS14PacketEntity.getEntityId()
			val dx = iS14PacketEntity.getPosX() / 32.0
			val dy = iS14PacketEntity.getPosY() / 32.0
			val dz = iS14PacketEntity.getPosZ() / 32.0

			mc.addScheduledTask(Runnable {
				if (target != null && realTargetPosition != null && entityId == target!!.entityId) {
					realTargetPosition.x += dx
					realTargetPosition.y += dy
					realTargetPosition.z += dz
				}
			})
		} else if (packet is S18PacketEntityTeleport) {
			val s18PacketEntityTeleport = packet
			val entityId = s18PacketEntityTeleport.entityId
			val x = s18PacketEntityTeleport.x / 32.0
			val y = s18PacketEntityTeleport.y / 32.0
			val z = s18PacketEntityTeleport.z / 32.0

			mc.addScheduledTask(Runnable {
				if (target != null && entityId == target!!.entityId) {
					realTargetPosition = Position(x, y, z)
				}
			})
		}
	}

	@EventTarget
	fun onRender3D(event: EventRender3D?) {
		if (target == null) {
			return
		}

		if (realTargetPosition.squareDistanceTo(target!!.posX, target!!.posY, target!!.posZ) > 0.00001 && !ServerUtils.isHypixel()) {
			GlStateManager.pushMatrix()
			GlStateManager.pushAttrib()
			GlStateManager.enableBlend()
			GlStateManager.disableTexture2D()
			GlStateManager.disableLighting()
			GL11.glDepthMask(false)

			val expand = 0.14

			ColorUtils.setColor(ColorUtils.applyAlpha(Shindo.getInstance().getColorManager().getCurrentColor().getInterpolateColor(0), 80).rgb)

			Render3DUtils.drawBoundingBox(mc.thePlayer.entityBoundingBox.offset(-mc.thePlayer.posX, -mc.thePlayer.posY, -mc.thePlayer.posZ)
				.offset(realTargetPosition.x, realTargetPosition.y, realTargetPosition.z)
				.expand(expand, expand, expand))

			GlStateManager.enableTexture2D()
			GlStateManager.enableLighting()
			GlStateManager.disableBlend()
			GL11.glDepthMask(true)
			GlStateManager.popAttrib()
			GlStateManager.popMatrix()
			GlStateManager.resetColor()
		}
	}

	inner class Position {
		internal var x: Double
		internal var y: Double
		internal var z: Double

		internal constructor(x: Double, y: Double, z: Double) {
			this.x = x
			this.y = y
			this.z = z
		}

		 internal fun squareDistanceTo(x: Double, y: Double, z: Double): Double {
			val d0: Double = x - this.x
			val d1: Double = y - this.y
			val d2: Double = z - this.z

			return d0 * d0 + d1 * d1 + d2 * d2
		}
	}
}
