package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.GlUtils
import com.shindoclient.utils.ServerUtils
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.gui.Gui
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.boss.BossStatus

class BossHealthMod: HUDMod(Lucide.TEXT_UNDERLINE_24, TranslateText.BOSS_HEALTH, TranslateText.BOSS_HEALTH_DESCRIPTION, "vanilahud", false) {
	@EventTarget
	fun onRender2D(event: EventRender2D?) {
		val bossHealthWidth = 182
		val scale = (BossStatus.healthScale * (bossHealthWidth + 1).toFloat()).toInt()

		if ((ServerUtils.isJoinServer() && BossStatus.bossName != null && BossStatus.statusBarTime > 0) || this.isEditing()) {
			val title = if (this.isEditing()) "Boss Health" else BossStatus.bossName

			GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getScale())

			mc.textureManager.bindTexture(Gui.icons)
			BossStatus.statusBarTime--
			mc.textureManager.bindTexture(Gui.icons)

			RenderUtils.drawTexturedModalRect(this.getX(), this.getY() + 14, 0, 74, bossHealthWidth, 5)
			RenderUtils.drawTexturedModalRect(this.getX(), this.getY() + 14, 0, 74, bossHealthWidth, 5)

			if (scale > 0) {
				RenderUtils.drawTexturedModalRect(this.getX(), this.getY() + 14, 0, 79, scale, 5)
			}

			fr.drawStringWithShadow(title, (((182 / 2) - (fr.getStringWidth(title) / 2)) + this.getX()).toFloat(), ((this.getY() - 10) + 13).toFloat(), 16777215)
			GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
			mc.textureManager.bindTexture(Gui.icons)

			GlUtils.stopScale()
		}

		this.setWidth(182)
		this.setHeight(20)
	}
}
