package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class Skin3DMod : Mod(Icons.STACK_24, TranslateText.SKIN_3D, TranslateText.SKIN_3D_DESCRIPTION, ModCategory.RENDER, "", false) {
    @JvmField val baseVoxelSize: Float = 1.15f
    val bodyVoxelWidthSize: Float = 1.05f
    val headVoxelSize: Float = 1.18f

    @JvmField val renderDistanceLOD: Int = 14

    init {
        instance = this
    }

    override fun onEnable() {
        super.onEnable()

        if (MoBendsMod.Companion.getInstance().isToggled()) {
            MoBendsMod.Companion.getInstance().setToggled(false)
        }
    }

    companion object {
        @JvmField val instance: Skin3DMod?
    }
}
