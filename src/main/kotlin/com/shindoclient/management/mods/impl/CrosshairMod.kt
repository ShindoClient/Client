package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRenderCrosshair
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.GlUtils
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.util.ResourceLocation

class CrosshairMod: Mod(Lucide.SquarePlus, TranslateText.CROSSHAIR, TranslateText.CROSSHAIR_DESCRIPTION, ModCategory.RENDER, "", false) {

	private val CROSSHAIR_TEXTURE = ResourceLocation("shindo/crosshair.png")

	private val hideThirdPersonViewSetting = BooleanSetting(TranslateText.HIDE_THIRD_PERSON_VIEW, this, false)
	private val customCrosshairSetting = BooleanSetting(TranslateText.CUSTOM_CROSSHAIR, this, false)
	private val typeSetting = NumberSetting(TranslateText.TYPE, this, 1.0, 0.0, 8.0, true)
	private val scaleSetting = NumberSetting(TranslateText.SCALE, this, 1.0, 0.3, 2.0, false)

	@EventTarget
	fun EventRenderCrosshair.onRenderCrosshair() {
		val sr = ScaledResolution(Minecraft.getMinecraft())

		if ((hideThirdPersonViewSetting.isToggled() && mc.gameSettings.thirdPersonView != 0)) {
			this.isCancelled = true
		}

		if (customCrosshairSetting.isToggled()) {
			this.isCancelled = true

			if ((!hideThirdPersonViewSetting.isToggled()) || (hideThirdPersonViewSetting.isToggled() && mc.gameSettings.thirdPersonView == 0)) {
				val index = typeSetting.getValueInt()

				GlStateManager.enableBlend()
				GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0)
				GlStateManager.enableAlpha()
				GlStateManager.enableDepth()
				mc.getTextureManager().bindTexture(CROSSHAIR_TEXTURE)
				GlUtils.startScale((sr.scaledWidth / 2 - 7).toFloat(), (sr.scaledHeight / 2 - 7).toFloat(), 16f, 16f, scaleSetting.getValueFloat())
				RenderUtils.drawTexturedModalRect(sr.scaledWidth / 2 - 7, sr.scaledHeight / 2 - 7, index * 16, 0, 16, 16)
				GlUtils.stopScale()
			}
		}
	}
}
