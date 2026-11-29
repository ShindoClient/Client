package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.util.ResourceLocation

enum class ProfileIcon(val id: Int, name: String) {
    COMMAND(0, "command"), CRAFTING_TABLE(1, "crafting_table"), FURNACE(2, "furnace"), GRASS(3, "grass"),
    HAY(4, "hay"), PUMPKIN(5, "pumpkin"), TNT(6, "tnt");

    val animation: SimpleAnimation = SimpleAnimation()

    val icon: ResourceLocation

    init {
        this.icon = ResourceLocation("shindo/icons/" + name + ".png")
    }

    companion object {
        fun getIconById(id: Int): ProfileIcon {
            for (pi in entries) {
                if (pi.id == id) {
                    return pi
                }
            }

            return GRASS
        }
    }
}
