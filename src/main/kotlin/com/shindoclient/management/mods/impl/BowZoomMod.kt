package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventFovUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.PlayerUtils
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.init.Items
import kotlin.math.abs
import kotlin.math.min

class BowZoomMod: Mod(Lucide.ArrowUpRight, TranslateText.BOW_ZOOM, TranslateText.BOW_ZOOM_DESCRIPTION, ModCategory.PLAYER, "", false) {
	private val factorSetting = NumberSetting(TranslateText.FACTOR, this, 5.0, 1.0, 15.0, true)
	private var lastFov = Float.NaN

	@EventTarget
	fun EventFovUpdate.onFovUpdate() {
		var base = 1.0f
		val entity: EntityPlayer = this.entity
		val item = entity.itemInUse
		val useDuration = entity.itemInUseDuration

		val bowFov = factorSetting.getValueFloat()

		if (item != null && item.item === Items.bow) {
			val duration = min(useDuration.toFloat(), 20.0f).toInt()
			val modifier: Float = PlayerUtils.MODIFIER_BY_TICK[duration]!!
			base -= modifier * bowFov
			this.fov = base
		}

		val currentFov: Float = this.fov
		if (java.lang.Float.isNaN(lastFov) || abs(currentFov - lastFov) > 0.001f) {
			lastFov = currentFov
			mc.renderGlobal.setDisplayListEntitiesDirty()
		}
	}
}
