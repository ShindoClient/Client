package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide

class Skin3DMod: Mod(Lucide.Layers2, TranslateText.SKIN_3D, TranslateText.SKIN_3D_DESCRIPTION, ModCategory.RENDER, "", false) {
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

	fun getBaseVoxelSize(): Float {
		return baseVoxelSize
	}

	fun getBodyVoxelWidthSize(): Float {
		return bodyVoxelWidthSize
	}

	fun getHeadVoxelSize(): Float {
		return headVoxelSize
	}

	fun getRenderDistanceLOD(): Int {
		return renderDistanceLOD
	}
	companion object {
		private lateinit var instance: Skin3DMod

		@JvmStatic
		fun getInstance(): Skin3DMod = instance
	}
}
