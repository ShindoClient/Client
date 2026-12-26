package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.Lucide


class ClearGlassMod: Mod(Lucide.Eraser, TranslateText.CLEAR_GLASS, TranslateText.CLEAR_GLASS_DESCRIPTION, ModCategory.RENDER, "", false) {

	private val normalSetting = BooleanSetting(TranslateText.NORMAL, this, true)
	private val stainedSetting = BooleanSetting(TranslateText.STAINED, this, true)

	private var prevNormal = false
	private var prevStained = false

	init {
		instance = this
	}

	@EventTarget
	fun EventUpdate.onUpdate() {
		if (prevNormal != normalSetting.isToggled()) {
			prevNormal = normalSetting.isToggled()
			mc.renderGlobal.loadRenderers()
		}

		if (prevStained != stainedSetting.isToggled()) {
			prevStained = stainedSetting.isToggled()
			mc.renderGlobal.loadRenderers()
		}
	}

	override fun onEnable() {
		prevNormal = normalSetting.isToggled()
		prevStained = stainedSetting.isToggled()
		super.onEnable()
		mc.renderGlobal.loadRenderers()
	}

	override fun onDisable() {
		super.onDisable()
		mc.renderGlobal.loadRenderers()
	}

	fun getNormalSetting(): BooleanSetting {
		return normalSetting
	}

	fun getStainedSetting(): BooleanSetting {
		return stainedSetting
	}

	companion object {
		private var instance: ClearGlassMod? = null

		@JvmStatic
		fun getInstance(): ClearGlassMod? {
			return instance
		}
	}
}
