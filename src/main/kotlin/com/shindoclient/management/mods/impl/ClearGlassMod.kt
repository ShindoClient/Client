package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class ClearGlassMod : Mod(Icons.SLIDE_ERASER_24, TranslateText.CLEAR_GLASS, TranslateText.CLEAR_GLASS_DESCRIPTION, ModCategory.RENDER, "", false) {
    @JvmField val normalSetting: BooleanSetting = BooleanSetting(TranslateText.NORMAL, this, true)
    @JvmField val stainedSetting: BooleanSetting = BooleanSetting(TranslateText.STAINED, this, true)

    private var prevNormal = false
    private var prevStained = false

    init {
        instance = this
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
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

    companion object {
        @JvmField val instance: ClearGlassMod?
    }
}
