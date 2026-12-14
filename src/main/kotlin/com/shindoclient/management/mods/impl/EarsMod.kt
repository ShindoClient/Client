package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.entity.AbstractClientPlayer
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.entity.RenderPlayer
import net.minecraft.util.ResourceLocation

class EarsMod: Mod(Lucide.SquareAxisVertical, TranslateText.EARS, TranslateText.EARS_DESCRIPTION, ModCategory.PLAYER, "cosmetic", false) {


	init {
		instance = this
	}

	companion object {
		private val LEFT_EAR_TEXTURE = ResourceLocation("shindo/cosmetics/ears/blackcatleft.png")
		private val RIGHT_EAR_TEXTURE = ResourceLocation("shindo/cosmetics/ears/blackcatright.png")

		private lateinit var instance: EarsMod

		@JvmStatic
		fun getInstance(): EarsMod {
			return instance
		}
		@JvmStatic
		fun drawLeft(entitylivingbaseIn: AbstractClientPlayer, partialTicks: Float, playerRenderer: RenderPlayer) {
			playerRenderer.bindTexture(LEFT_EAR_TEXTURE)
			val i = 0
			val f = entitylivingbaseIn.prevRotationYaw + (entitylivingbaseIn.rotationYaw - entitylivingbaseIn.prevRotationYaw) * partialTicks - (entitylivingbaseIn.prevRenderYawOffset + (entitylivingbaseIn.renderYawOffset - entitylivingbaseIn.prevRenderYawOffset) * partialTicks)
			val f1 = entitylivingbaseIn.prevRotationPitch + (entitylivingbaseIn.rotationPitch - entitylivingbaseIn.prevRotationPitch) * partialTicks
			GlStateManager.pushMatrix()
			setup(f, f1, i.toFloat())
			val f2 = 1.3333334f
			GlStateManager.scale(f2, f2, f2)
			if (entitylivingbaseIn.isSneaking) {
				GlStateManager.translate(0f, .2f, 0.0f)
			}

			playerRenderer.getMainModel().renderDeadmau5Head(0.0625f)
			GlStateManager.popMatrix()
		}

		@JvmStatic
		fun drawRight(entitylivingbaseIn: AbstractClientPlayer, pt: Float, playerRenderer: RenderPlayer) {
			playerRenderer.bindTexture(RIGHT_EAR_TEXTURE);
			val i = 1
			val f = entitylivingbaseIn.prevRotationYaw + (entitylivingbaseIn.rotationYaw - entitylivingbaseIn.prevRotationYaw) * pt - (entitylivingbaseIn.prevRenderYawOffset + (entitylivingbaseIn.renderYawOffset - entitylivingbaseIn.prevRenderYawOffset) * pt)
			val f1 = entitylivingbaseIn.prevRotationPitch + (entitylivingbaseIn.rotationPitch - entitylivingbaseIn.prevRotationPitch) * pt
			GlStateManager.pushMatrix()
			setup(f, f1, i.toFloat())
			val f2 = 1.3333334f
			GlStateManager.scale(f2, f2, f2)
			if (entitylivingbaseIn.isSneaking) {
				GlStateManager.translate(0f, .2f, 0.0f)
			}
			playerRenderer.getMainModel().renderDeadmau5Head(0.0625f)
			GlStateManager.popMatrix()
		}

		fun setup(f: Float, f1: Float, i: Float) {
			GlStateManager.rotate(f, 0.0f, 1.0f, 0.0f)
			GlStateManager.rotate(f1, 1.0f, 0.0f, 0.0f)
			GlStateManager.translate(0.375f * (i * 2f - 1f), 0.0f, 0.0f)
			GlStateManager.translate(0.0f, -0.375f, 0.0f)
			GlStateManager.rotate(-f1, 1.0f, 0.0f, 0.0f)
			GlStateManager.rotate(-f, 0.0f, 1.0f, 0.0f)
		}
	}
}
