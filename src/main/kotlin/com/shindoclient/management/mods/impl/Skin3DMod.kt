package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod

class Skin3DMod : Mod(Icons.STACK_24, TranslateText.SKIN_3D, TranslateText.SKIN_3D_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val baseVoxelSize: Float = 1.15f
    private val bodyVoxelWidthSize: Float = 1.05f
    private val headVoxelSize: Float = 1.18f

    private val renderDistanceLOD: Int = 14

    init {
        instance = this
    }

    override fun onEnable() {
        super.onEnable()

        if (MoBendsMod.getInstance().isToggled()) {
            MoBendsMod.getInstance().setToggled(false)
        }
    }

    fun getRenderDistanceLOD() = renderDistanceLOD
    fun getBaseVoxelSize() = baseVoxelSize
    fun getBodyVoxelWidthSize() = bodyVoxelWidthSize
    fun getHeadVoxelSize() = headVoxelSize
    companion object {
        private lateinit var instance: Skin3DMod

        @JvmStatic
        fun getInstance() = instance
    }
}
