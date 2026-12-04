package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRenderHitbox
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.RenderGlobal
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.item.EntityArmorStand
import net.minecraft.util.AxisAlignedBB
import org.lwjgl.opengl.GL11
import java.awt.Color

class HitBoxMod: Mod(Lucide.MAXIMIZE_24, TranslateText.HITBOX, TranslateText.HITBOX_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val eyeHeightColor: Color = Color.RED
	private val lookVectorColor: Color = Color.BLUE

	private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color(255, 255, 255), false)
	private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)
	private val boundingBoxSetting = BooleanSetting(TranslateText.BOUNDING_BOX, this, true)
	private val eyeHeightSetting = BooleanSetting(TranslateText.EYE_HEIGHT, this, true)
	private val lookVectorSetting = BooleanSetting(TranslateText.LOOK_VECTOR, this, true)

	private val lineWidthSetting = NumberSetting(TranslateText.LINE_WIDTH, this, 2.0, 1.0, 5.0, true)

	@EventTarget
	fun onRenderHitbox(event: EventRenderHitbox) {
		val half = event.entity.width / 2.0f

		event.isCancelled = true

		if (event.entity is EntityArmorStand) {
			return
		}

		GlStateManager.depthMask(false)
		GlStateManager.disableTexture2D()
		GlStateManager.disableLighting()
		GlStateManager.disableCull()
		GlStateManager.enableBlend()
		GL11.glLineWidth(lineWidthSetting.getValueFloat())

		if (boundingBoxSetting.isToggled()) {
			val box = event.entity.entityBoundingBox
			val offsetBox = AxisAlignedBB(box.minX - event.entity.posX + event.x, box.minY - event.entity.posY + event.y, box.minZ - event.entity.posZ + event.z, box.maxX - event.entity.posX + event.x, box.maxY - event.entity.posY + event.y, box.maxZ - event.entity.posZ + event.z)
			val boundingBoxColor = colorSetting.getColor()
			RenderGlobal.drawOutlinedBoundingBox(offsetBox, boundingBoxColor.red, boundingBoxColor.green, boundingBoxColor.blue, (alphaSetting.getValue() * 255).toInt())
		}

		if (eyeHeightSetting.isToggled() && event.entity is EntityLivingBase) {
			RenderGlobal.drawOutlinedBoundingBox(AxisAlignedBB(event.x - half, event.y + event.entity.eyeHeight - 0.009999999776482582, event.z - half, event.x + half, event.y + event.entity
				.eyeHeight + 0.009999999776482582, event.z + half), eyeHeightColor.red, eyeHeightColor.green, eyeHeightColor.blue, (alphaSetting.getValue() * 255).toInt())
		}

		if (lookVectorSetting.isToggled()) {
			val tessellator = Tessellator.getInstance()
			val worldrenderer = tessellator.worldRenderer

			val look = event.entity.getLook(event.partialTicks)
			worldrenderer.begin(3, DefaultVertexFormats.POSITION_COLOR)
			worldrenderer.pos(event.x, event.y + event.entity.eyeHeight, event.z).color(0, 0, 255, 255).endVertex()
			worldrenderer.pos(event.x + look.xCoord * 2, event.y + event.entity.eyeHeight + look.yCoord * 2, event.z + look.zCoord * 2)
				.color(lookVectorColor.red, lookVectorColor.green, lookVectorColor.blue, (alphaSetting.getValue() * 255).toInt())
				.endVertex()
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

		if (mc.renderManager != null) {
			mc.renderManager.isDebugBoundingBox = true
		}
	}

	override fun onDisable() {
		super.onDisable()

		if (mc.renderManager != null) {
			mc.renderManager.isDebugBoundingBox = false
		}
	}
}
