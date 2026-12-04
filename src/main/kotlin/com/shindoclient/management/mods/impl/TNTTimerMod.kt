package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRenderTNT
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ServerUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.item.EntityTNTPrimed
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import org.lwjgl.opengl.GL11
import java.awt.Color
import java.text.DecimalFormat
import java.util.*
import kotlin.math.min

class TNTTimerMod: SimpleHUDMod(Lucide.SHIFTS_ACTIVITY_24, TranslateText.TNT_TIMER, TranslateText.TNT_TIMER_DESCRIPTION, "", false) {
	private val timeFormatter = DecimalFormat("0.00")
	private var currentTNT: EntityTNTPrimed? = null
	private val partialTicks = 0f

	private val typeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.TAG, ArrayList<Option?>(Arrays.asList<Option?>(Option(TranslateText.TAG), Option(TranslateText.HUD))))

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		val option = typeSetting.getOption()

		if (option.getTranslate() == TranslateText.HUD) {
			this.draw()
			this.setCategory(ModCategory.HUD)
			this.setDraggable(true)
		} else {
			this.setDraggable(false)
			this.setCategory(ModCategory.RENDER)
		}
	}

	@EventTarget
	fun onRenderTNT(event: EventRenderTNT) {
		val option = typeSetting.getOption()

		if (option.getTranslate() == TranslateText.TAG) {
			val fuseTimer = if (ServerUtils.isHypixel()) event.entity.fuse - 28 else event.entity.fuse

			if (fuseTimer >= 1) {
				val distance = event.entity.getDistanceSqToEntity(event.tntRenderer.getRenderManager().livingPlayer)

				if (distance <= 4096.0) {
					val number = (fuseTimer.toFloat() - event.partialTicks) / 20.0f
					val time = timeFormatter.format(number.toDouble())
					val fontrenderer = event.tntRenderer.fontRendererFromRenderManager

					GlStateManager.pushMatrix()
					GlStateManager.translate(event.x.toFloat() + 0.0f, event.y.toFloat() + event.entity.height + 0.5f, event.z.toFloat())
					GL11.glNormal3f(0.0f, 1.0f, 0.0f)
					GlStateManager.rotate(-event.tntRenderer.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f)
					var xMultiplier: Byte = 1

					if (Minecraft.getMinecraft().gameSettings.thirdPersonView == 2) {
						xMultiplier = -1
					}

					val scale = 0.02666667f

					GlStateManager.rotate(event.tntRenderer.getRenderManager().playerViewX * xMultiplier.toFloat(), 1.0f, 0.0f, 0.0f)
					GlStateManager.scale(-scale, -scale, scale)
					GlStateManager.disableLighting()
					GlStateManager.depthMask(false)
					GlStateManager.disableDepth()
					GlStateManager.enableBlend()
					GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
					val tessellator = Tessellator.getInstance()
					val worldrenderer = tessellator.worldRenderer
					val stringWidth = fontrenderer.getStringWidth(time) shr 1
					val green = min(fuseTimer.toFloat() / (if (ServerUtils.isHypixel()) 52.0f else 80.0f), 1.0f)
					val color = Color(1.0f - green, green, 0.0f)

					GlStateManager.enableDepth()
					GlStateManager.depthMask(true)
					GlStateManager.disableTexture2D()
					worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR)
					worldrenderer.pos((-stringWidth - 1).toDouble(), -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex()
					worldrenderer.pos((-stringWidth - 1).toDouble(), 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex()
					worldrenderer.pos((stringWidth + 1).toDouble(), 8.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex()
					worldrenderer.pos((stringWidth + 1).toDouble(), -1.0, 0.0).color(0.0f, 0.0f, 0.0f, 0.25f).endVertex()
					tessellator.draw()
					GlStateManager.enableTexture2D()
					fontrenderer.drawString(time, -fontrenderer.getStringWidth(time) shr 1, 0, color.rgb)
					GlStateManager.enableLighting()
					GlStateManager.disableBlend()
					GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
					GlStateManager.popMatrix()
				}
			}
		}
	}

	override fun getText(): String {
		if ((mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null && mc.objectMouseOver.typeOfHit == MovingObjectType.ENTITY && mc.objectMouseOver.entityHit is EntityTNTPrimed)) {
			currentTNT = mc.objectMouseOver.entityHit as EntityTNTPrimed
		}

		if (currentTNT != null) {
			val fuseTimer = if (ServerUtils.isHypixel()) currentTNT!!.fuse - 28 else currentTNT!!.fuse

			if (fuseTimer >= 1) {
				val number = (fuseTimer.toFloat() - partialTicks) / 20.0f
				val time = timeFormatter.format(number.toDouble())

				return time + "s"
			} else {
				currentTNT = null
			}
		}

		return "There is no TNT"
	}
}
