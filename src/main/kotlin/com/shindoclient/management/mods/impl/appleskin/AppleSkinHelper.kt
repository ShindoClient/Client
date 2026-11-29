package com.shindoclient.management.mods.impl.appleskin

import net.minecraft.item.ItemStack
import net.minecraft.item.ItemFood
import com.shindoclient.injection.interfaces.IMixinItemFood
import net.minecraft.potion.Potion

object AppleSkinHelper {
    fun getFoodValues(stack: ItemStack): FoodValues {
        val food = stack.getItem() as ItemFood?
        val hunger = if (food != null) food.getHealAmount(stack) else 0
        val saturationModifier = if (food != null) food.getSaturationModifier(stack) else 0f

        return FoodValues(hunger, saturationModifier)
    }

    fun isRottenFood(stack: ItemStack): Boolean {
        if (stack.getItem() !is ItemFood) {
            return false
        }

        val food = stack.getItem() as ItemFood

        if (food.getPotionEffect(stack) != null) {
            return Potion.potionTypes[(food as IMixinItemFood).getPotionID()].isBadEffect()
        }

        return false
    }
}
