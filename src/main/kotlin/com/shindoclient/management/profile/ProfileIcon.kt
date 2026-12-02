package com.shindoclient.management.profile

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.profile.ProfileIcon
import net.minecraft.util.ResourceLocation

enum class ProfileIcon {
    COMMAND(0, "command"), CRAFTING_TABLE(1, "crafting_table"), FURNACE(2, "furnace"), GRASS(3, "grass"),
    HAY(4, "hay"), PUMPKIN(5, "pumpkin"), TNT(6, "tnt");

    private var animation = SimpleAnimation()

    private var id: Int
    private var icon: ResourceLocation? = null

    constructor(id: Int, name: String) {
        this.id = id
        this.icon = ResourceLocation("shindo/icons/$name.png")
    }

    fun getIcon(): ResourceLocation {
        return icon!!
    }

    fun getId(): Int {
        return id
    }

    fun getAnimation(): SimpleAnimation {
        return animation
    }

    companion object{

        @JvmStatic
        fun getIconById(id: Int): ProfileIcon {
            for (pi in entries) {
                if (pi.getId() == id) {
                    return pi
                }
            }

            return GRASS
        }
    }

}
