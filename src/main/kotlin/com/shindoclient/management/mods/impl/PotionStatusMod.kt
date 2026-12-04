package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.GlUtils
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.resources.I18n
import net.minecraft.potion.Potion
import net.minecraft.potion.PotionEffect
import net.minecraft.util.ResourceLocation
import java.util.*

class PotionStatusMod: HUDMod(Lucide.BEAKER_24, TranslateText.POTION_STATUS, TranslateText.POTION_STATUS_DESCRIPTION, "", false) {
	private var maxString = 0
	private var prevPotionCount = 0

	private val compactSetting = BooleanSetting(TranslateText.COMPACT, this, false)

	private var potions: MutableCollection<PotionEffect>? = null

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		if (this.isEditing() || mc.thePlayer == null) {
			potions = Arrays.asList<PotionEffect?>(PotionEffect(1, 0), PotionEffect(10, 0))
		} else {
			potions = mc.thePlayer.activePotionEffects
		}
	}

	@EventTarget
	fun onRenderNVG(event: EventNVG) {
		drawNanoVG(event.renderer())
	}

	@EventTarget
	fun onRender2D(event: EventRender2D?) {
		if (!potions!!.isEmpty()) {
			val ySize = if (compactSetting.isToggled()) 22 else 23
			var offsetY = 16

			for (potioneffect in potions!!) {
				val potion = Potion.potionTypes[potioneffect.potionID]
				GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
				mc.textureManager.bindTexture(ResourceLocation("textures/gui/container/inventory.png"))
				val index = potion.statusIconIndex
				GlStateManager.enableBlend()

				GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getScale())

				if (compactSetting.isToggled()) {
					GlUtils.startScale(((this.getX() + 21) - 20).toFloat(), (this.getY() + offsetY) - 11 - offsetY - 2f, 18f, 18f, 0.72f)
					RenderUtils.drawTexturedModalRect((this.getX() + 21) - 20, (this.getY() + offsetY) - 11, 0 + index % 8 * 18, 198 + index / 8 * 18, 18, 18)
					GlUtils.stopScale()
				} else {
					RenderUtils.drawTexturedModalRect((this.getX() + 21) - 17, (this.getY() + offsetY) - 12, 0 + index % 8 * 18, 198 + index / 8 * 18, 18, 18)
				}

				GlUtils.stopScale()

				offsetY += ySize
			}
		}
	}

	private fun drawNanoVG(nvg: NanoVGManager) {
		val ySize = if (compactSetting.isToggled()) 16 else 23
		var offsetY = 16

		if (potions!!.isEmpty()) {
			maxString = 0
		}

		if (!potions!!.isEmpty()) {
			this.drawBackground((maxString + 29).toFloat(), ((ySize * potions!!.size) + 2).toFloat())

			for (potioneffect in potions!!) {
				val potion = Potion.potionTypes[potioneffect.potionID]

				var name = I18n.format(potion.name, *arrayOfNulls<Any>(0))

				if (potioneffect.amplifier == 1) {
					name = name + " " + I18n.format("enchantment.level.2", *arrayOfNulls<Any>(0))
				} else if (potioneffect.amplifier == 2) {
					name = name + " " + I18n.format("enchantment.level.3", *arrayOfNulls<Any>(0))
				} else if (potioneffect.amplifier == 3) {
					name = name + " " + I18n.format("enchantment.level.4", *arrayOfNulls<Any>(0))
				}

				val time = Potion.getDurationString(potioneffect)

				if (compactSetting.isToggled()) {
					this.drawText(name + " | " + time, 20f, offsetY - 10.5f, 9f, getHudFont(1))
				} else {
					this.drawText(name, 25f, (offsetY - 12).toFloat(), 9f, getHudFont(1))
					this.drawText(time, 25f, (offsetY - 1).toFloat(), 8f, getHudFont(1))
				}

				offsetY += ySize

				if (compactSetting.isToggled()) {
					val totalWidth = nvg.getTextWidth(name + " | " + time, 9f, getHudFont(1))

					if (maxString < totalWidth || prevPotionCount != potions!!.size) {
						maxString = totalWidth.toInt() - 4
					}
				} else {
					val levelWidth = nvg.getTextWidth(name, 9f, getHudFont(1))
					val timeWidth = nvg.getTextWidth(time, 9f, getHudFont(1))

					if (maxString < levelWidth || maxString < timeWidth || prevPotionCount != potions!!.size) {
						if (levelWidth > timeWidth) {
							maxString = (levelWidth).toInt()
						} else {
							maxString = (timeWidth).toInt()
						}

						prevPotionCount = potions!!.size
					}
				}
			}
		}

		this.setWidth(maxString + 29)
		this.setHeight((ySize * 2) + 2)
	}
}
