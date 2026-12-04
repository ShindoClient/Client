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

class FovModifierMod: Mod(Lucide.DUAL_SCREEN_VERTICAL_SCROLL_24, TranslateText.FOV_MODIFIER, TranslateText.FOV_MODIFIER_DESCRIPTION, ModCategory.PLAYER, "", false) {
	private val sprintingSetting = NumberSetting(TranslateText.SPRINTING, this, 1.0, -5.0, 5.0, false)
	private val bowSetting = NumberSetting(TranslateText.BOW, this, 1.0, -5.0, 5.0, false)
	private val speedSetting = NumberSetting(TranslateText.SPEED, this, 1.0, -5.0, 5.0, false)
	private val slownessSetting = NumberSetting(TranslateText.SLOWNESS, this, 1.0, -5.0, 5.0, false)

	@EventTarget
	fun onFovUpdate(event: EventFovUpdate) {
		var base = 1.0f
		val entity: EntityPlayer = event.entity
		val item = entity.itemInUse
		val useDuration = entity.itemInUseDuration

		val sprintingFov = sprintingSetting.getValueFloat()
		val bowFov = bowSetting.getValueFloat()
		val speedFov = speedSetting.getValueFloat()
		val slownessFov = slownessSetting.getValueFloat()

		if (entity.isSprinting) {
			base += (0.15000000596046448 * sprintingFov).toFloat()
		}

		if (item != null && item.item === Items.bow) {
			val duration = min(useDuration.toFloat(), 20.0f).toInt()
			val modifier: Float = PlayerUtils.MODIFIER_BY_TICK.get(duration)!!
			base -= modifier * bowFov
		}

		val effects = entity.activePotionEffects
		if (!effects.isEmpty()) {
			for (effect in effects) {
				val potionID = effect.potionID
				if (potionID == 1) {
					base += 0.1f * (effect.amplifier + 1) * speedFov
				}

				if (potionID == 2) {
					base += -0.075f * (effect.amplifier + 1) * slownessFov
				}
			}
		}

		event.fov = base
	}
}
