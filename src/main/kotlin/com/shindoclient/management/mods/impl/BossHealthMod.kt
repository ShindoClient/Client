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

class BossHealthMod: HUDMod(Lucide.MonitorActivity, TranslateText.BOSS_HEALTH, TranslateText.BOSS_HEALTH_DESCRIPTION, "vanilahud", false) {
	@EventTarget
	fun EventRender2D.onRender2D() {
		val bossHealthWidth = 182
		val scale = (BossStatus.healthScale * (bossHealthWidth + 1).toFloat()).toInt()

		if ((ServerUtils.isJoinServer() && BossStatus.bossName != null && BossStatus.statusBarTime > 0) || isEditing()) {
			val title = if (isEditing()) "Boss Health" else BossStatus.bossName

			GlUtils.startScale(getX().toFloat(), getY().toFloat(), getScale())

			mc.textureManager.bindTexture(Gui.icons)
			BossStatus.statusBarTime--
			mc.textureManager.bindTexture(Gui.icons)

			RenderUtils.drawTexturedModalRect(getX(), getY() + 14, 0, 74, bossHealthWidth, 5)
			RenderUtils.drawTexturedModalRect(getX(), getY() + 14, 0, 74, bossHealthWidth, 5)

			if (scale > 0) {
				RenderUtils.drawTexturedModalRect(getX(), getY() + 14, 0, 79, scale, 5)
			}

			fr.drawStringWithShadow(title, (((182 / 2) - (fr.getStringWidth(title) / 2)) + getX()).toFloat(), ((getY() - 10) + 13).toFloat(), 16777215)
			GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
			mc.textureManager.bindTexture(Gui.icons)

			GlUtils.stopScale()
		}

		setWidth(182)
		setHeight(20)
	}
}
