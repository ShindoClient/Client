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
import kotlin.math.min

class BowZoomMod: Mod(Lucide.ARROW_UP_RIGHT_24, TranslateText.BOW_ZOOM, TranslateText.BOW_ZOOM_DESCRIPTION, ModCategory.PLAYER, "", false) {
	private val factorSetting = NumberSetting(TranslateText.FACTOR, this, 5.0, 1.0, 15.0, true)

	@EventTarget
	fun onFovUpdate(event: EventFovUpdate) {
		var base = 1.0f
		val entity: EntityPlayer = event.entity
		val item = entity.itemInUse
		val useDuration = entity.itemInUseDuration

		val bowFov = factorSetting.getValueFloat()

		if (item != null && item.item === Items.bow) {
			val duration = min(useDuration.toFloat(), 20.0f).toInt()
			val modifier: Float = PlayerUtils.MODIFIER_BY_TICK.get(duration)!!
			base -= modifier * bowFov
			event.fov = base
		}
		mc.renderGlobal.setDisplayListEntitiesDirty()
	}
}
