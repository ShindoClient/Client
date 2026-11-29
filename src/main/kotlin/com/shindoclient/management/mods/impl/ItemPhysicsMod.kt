package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class ItemPhysicsMod : Mod(Icons.ARROW_SQUARE_DOWN_24, TranslateText.ITEM_PHYSICS, TranslateText.ITEM_PHYSICS_DESCRIPTION, ModCategory.RENDER, "gravity", false) {
    val speedSetting: NumberSetting = NumberSetting(TranslateText.SPEED, this, 1.0, 0.5, 4.0, false)

    init {
        instance = this
    }

    override fun onEnable() {
        super.onEnable()

        if (Items2DMod.Companion.getInstance().isToggled()) {
            Items2DMod.Companion.getInstance().setToggled(false)
        }
    }

    companion object {
        val instance: ItemPhysicsMod?
    }
}
