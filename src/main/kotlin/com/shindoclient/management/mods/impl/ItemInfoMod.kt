package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRenderSelectedItem
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.PlayerUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.enchantment.EnchantmentHelper
import net.minecraft.item.ItemPotion
import net.minecraft.item.ItemStack
import net.minecraft.potion.Potion
import net.minecraft.potion.PotionEffect
import net.minecraft.util.EnumChatFormatting
import net.minecraft.util.StatCollector

@Suppress("PrivatePropertyName")
class ItemInfoMod: Mod(Lucide.BadgeQuestionMark, TranslateText.ITEM_INFO, TranslateText.ITEM_INFO_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val potionColorSetting = BooleanSetting(TranslateText.POTION_COLOR, this, false)

	@EventTarget
	fun onRenderTooltip(event: EventRenderSelectedItem) {
		val heldItemStack = mc.thePlayer.inventory.getCurrentItem()

		val sr = ScaledResolution(Minecraft.getMinecraft())

		var addY = 70

		if (heldItemStack != null) {
			var s1 = ""

			s1 = if (heldItemStack.item is ItemPotion) {
				this.getPotionEffectString(heldItemStack)
			} else {
				this.getEnchantmentString(heldItemStack)
			}

			if (PlayerUtils.isCreative()) {
				addY = 55
			}

			fr.drawStringWithShadow(s1, ((sr.scaledWidth / 2) - (mc.fontRendererObj.getStringWidth(s1) / 2)).toFloat(), (sr.scaledHeight - addY - 1).toFloat(), event.color)
		}
	}

	private fun getPotionEffectString(heldItemStack: ItemStack): String {
		val potion = heldItemStack.item as ItemPotion
		val effects: MutableList<*>? = potion.getEffects(heldItemStack)

		if (effects == null) {
			return ""
		} else {
			val potionBuilder = StringBuilder()
			val iterator: MutableIterator<*> = effects.iterator()

			while (iterator.hasNext()) {
				val entry = iterator.next() as PotionEffect
				val duration = entry.duration / 20

				if (potionColorSetting.isToggled()) {
					when (entry.potionID) {
						Potion.moveSpeed.getId() -> potionBuilder.append(EnumChatFormatting.AQUA)
						Potion.regeneration.getId() -> potionBuilder.append(EnumChatFormatting.LIGHT_PURPLE)
						Potion.poison.getId() -> potionBuilder.append(EnumChatFormatting.DARK_GREEN)
						Potion.jump.getId() -> potionBuilder.append(EnumChatFormatting.GREEN)
						Potion.fireResistance.getId() -> potionBuilder.append(EnumChatFormatting.GOLD)
						Potion.heal.getId() -> potionBuilder.append(EnumChatFormatting.RED)
						Potion.moveSlowdown.getId() -> potionBuilder.append(EnumChatFormatting.GRAY)
						Potion.nightVision.getId() -> potionBuilder.append(EnumChatFormatting.DARK_BLUE)
						Potion.damageBoost.getId() -> potionBuilder.append(EnumChatFormatting.DARK_PURPLE)
					}
				}

				potionBuilder.append(StatCollector.translateToLocal(entry.effectName))
				potionBuilder.append(EnumChatFormatting.WHITE)
				potionBuilder.append(" ")
				potionBuilder.append(entry.amplifier + 1)
				potionBuilder.append(" ")
				potionBuilder.append("(")
				potionBuilder.append((duration / 60).toString() + String.format(":%02d", *arrayOf<Any?>(duration % 60)))
				potionBuilder.append(") ")
			}

			return potionBuilder.toString().trim { it <= ' ' }
		}
	}

	private fun getEnchantmentString(heldItemStack: ItemStack): String {
		val enchantBuilder = StringBuilder()
		val en: MutableMap<*, *> = EnchantmentHelper.getEnchantments(heldItemStack)
		val iterator: MutableIterator<*> = en.entries.iterator()

		while (iterator.hasNext()) {
			val entry = iterator.next() as MutableMap.MutableEntry<*, *>

			enchantBuilder.append(this.ENCHANTMENT_SHORT_NAME[entry.key] as String?)
			enchantBuilder.append(" ")
			enchantBuilder.append(entry.value)
			enchantBuilder.append(" ")
		}

		return enchantBuilder.toString().trim { it <= ' ' }
	}

	private val ENCHANTMENT_SHORT_NAME: MutableMap<*, *> = object: HashMap<Any?, Any?>() {
		init {
			this.put(0, "P")
			this.put(1, "FP")
			this.put(2, "FF")
			this.put(3, "BP")
			this.put(4, "PP")
			this.put(5, "R")
			this.put(6, "AA")
			this.put(7, "T")
			this.put(8, "DS")
			this.put(9, "FW")
			this.put(16, "SH")
			this.put(17, "SM")
			this.put(18, "BoA")
			this.put(19, "KB")
			this.put(20, "FA")
			this.put(21, "L")
			this.put(32, "EFF")
			this.put(33, "ST")
			this.put(34, "UNB")
			this.put(35, "F")
			this.put(48, "POW")
			this.put(49, "PUN")
			this.put(50, "FLA")
			this.put(51, "INF")
			this.put(61, "LoS")
			this.put(62, "LU")
			this.put(70, "MEN")
		}
	}
}
