package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.util.EnumChatFormatting
import net.minecraft.item.ItemStack
import com.shindoclient.utils.PlayerUtils
import net.minecraft.enchantment.EnchantmentHelper
import net.minecraft.item.ItemPotion
import net.minecraft.potion.PotionEffect
import com.shindoclient.events.impl.EventRenderSelectedItem
import net.minecraft.util.StatCollector
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.potion.Potion
import java.lang.StringBuilder
import java.util.HashMap

class ItemInfoMod : Mod(Icons.TAG_QUESTION_MARK_24, TranslateText.ITEM_INFO, TranslateText.ITEM_INFO_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val potionColorSetting = BooleanSetting(TranslateText.POTION_COLOR, this, false)

    @EventTarget fun onRenderTooltip(event: EventRenderSelectedItem) {
        val heldItemStack = mc.thePlayer.inventory.getCurrentItem()

        val sr = ScaledResolution(Minecraft.getMinecraft())

        var addY = 70

        if (heldItemStack != null) {
            var s1 = ""

            if (heldItemStack.getItem() is ItemPotion) {
                s1 = this.getPotionEffectString(heldItemStack)
            } else {
                s1 = this.getEnchantmentString(heldItemStack)
            }

            if (PlayerUtils.isCreative()) {
                addY = 55
            }

            fr.drawStringWithShadow(s1, ((sr.getScaledWidth() / 2) - (mc.fontRendererObj.getStringWidth(s1) / 2)).toFloat(), (sr.getScaledHeight() - addY - 1).toFloat(), event.getColor())
        }
    }

    private fun getPotionEffectString(heldItemStack: ItemStack): String {
        val potion = heldItemStack.getItem() as ItemPotion
        val effects: MutableList<*>? = potion.getEffects(heldItemStack)

        if (effects == null) {
            return ""
        } else {
            val potionBuilder = StringBuilder()
            val iterator: MutableIterator<*> = effects.iterator()

            while (iterator.hasNext()) {
                val entry = iterator.next() as PotionEffect
                val duration = entry.getDuration() / 20

                if (potionColorSetting.isToggled()) {
                    if (entry.getPotionID() == Potion.moveSpeed.getId()) {
                        potionBuilder.append(EnumChatFormatting.AQUA)
                    }
                    if (entry.getPotionID() == Potion.regeneration.getId()) {
                        potionBuilder.append(EnumChatFormatting.LIGHT_PURPLE)
                    }
                    if (entry.getPotionID() == Potion.poison.getId()) {
                        potionBuilder.append(EnumChatFormatting.DARK_GREEN)
                    }
                    if (entry.getPotionID() == Potion.jump.getId()) {
                        potionBuilder.append(EnumChatFormatting.GREEN)
                    }
                    if (entry.getPotionID() == Potion.fireResistance.getId()) {
                        potionBuilder.append(EnumChatFormatting.GOLD)
                    }
                    if (entry.getPotionID() == Potion.heal.getId()) {
                        potionBuilder.append(EnumChatFormatting.RED)
                    }
                    if (entry.getPotionID() == Potion.moveSlowdown.getId()) {
                        potionBuilder.append(EnumChatFormatting.GRAY)
                    }
                    if (entry.getPotionID() == Potion.nightVision.getId()) {
                        potionBuilder.append(EnumChatFormatting.DARK_BLUE)
                    }
                    if (entry.getPotionID() == Potion.damageBoost.getId()) {
                        potionBuilder.append(EnumChatFormatting.DARK_PURPLE)
                    }
                }

                potionBuilder.append(StatCollector.translateToLocal(entry.getEffectName()))
                potionBuilder.append(EnumChatFormatting.WHITE)
                potionBuilder.append(" ")
                potionBuilder.append(entry.getAmplifier() + 1)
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

            enchantBuilder.append(this.ENCHANTMENT_SHORT_NAME.get(entry.key) as String?)
            enchantBuilder.append(" ")
            enchantBuilder.append(entry.value)
            enchantBuilder.append(" ")
        }

        return enchantBuilder.toString().trim { it <= ' ' }
    }

    private val ENCHANTMENT_SHORT_NAME: MutableMap<*, *> = object : HashMap<Any?, Any?>() {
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
