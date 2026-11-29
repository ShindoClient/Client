package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class AnimationsMod : Mod(Icons.FAST_ACCELERATION_24, TranslateText.OLD_ANIMATION, TranslateText.OLD_ANIMATION_DESCRIPTION, ModCategory.RENDER, "oldoam1.7smoothsneak", false) {
    @JvmField val blockHitSetting: BooleanSetting = BooleanSetting(TranslateText.BLOCK_HIT, this, true)
    @JvmField val pushingSetting: BooleanSetting = BooleanSetting(TranslateText.PUSHING, this, true)
    @JvmField val pushingParticleSetting: BooleanSetting = BooleanSetting(TranslateText.PUSHING_PARTICLES, this, true)
    @JvmField val sneakSetting: BooleanSetting = BooleanSetting(TranslateText.SNEAK, this, true)
    @JvmField val smoothSneakSetting: BooleanSetting = BooleanSetting(TranslateText.SNEAKSMOOTH, this, false)
    private val smoothSneakSpeedSetting = NumberSetting(TranslateText.SMOOTH_SPEED, this, 6.0, 0.5, 20.0, false)
    @JvmField val healthSetting: BooleanSetting = BooleanSetting(TranslateText.HEALTH, this, true)

    @JvmField val armorDamageSetting: BooleanSetting = BooleanSetting(TranslateText.ARMOR_DAMAGE, this, false)
    @JvmField val itemSwitchSetting: BooleanSetting = BooleanSetting(TranslateText.ITEM_SWITCH, this, false)
    @JvmField val rodSetting: BooleanSetting = BooleanSetting(TranslateText.ROD, this, false)

    init {
        instance = this
    }

    fun getSmoothSneakSpeedSetting(): Float {
        return smoothSneakSpeedSetting.getValueFloat()
    }

    companion object {
        @JvmField val instance: AnimationsMod?
    }
}
