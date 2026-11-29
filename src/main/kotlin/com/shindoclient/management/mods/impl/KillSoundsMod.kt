package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.SoundSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.Sound
import net.minecraft.entity.EntityLivingBase
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.impl.EventMotionUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.util.ResourceLocation
import java.io.File
import java.lang.Exception

class KillSoundsMod : Mod(Icons.HEADPHONES_SOUND_WAVE_24, TranslateText.KILL_SOUNDS, TranslateText.KILL_SOUNDS_DESCRIPTION, ModCategory.OTHER, "oof", false) {
    private var target: EntityLivingBase? = null

    private var prevCustomSound: File? = null

    private val oofSound = Sound()
    private val customSound = Sound()

    private val volumeSetting = NumberSetting(TranslateText.VOLUME, this, 0.5, 0.0, 1.0, false)
    private val customSoundSetting = BooleanSetting(TranslateText.CUSTOM_SOUND, this, false)
    private val soundSetting = SoundSetting(TranslateText.SOUND, this)

    @EventTarget fun onTick(event: EventTick?) {
        if (customSoundSetting.isToggled()) {
            if (soundSetting.getSound() != null) {
                if (prevCustomSound !== soundSetting.getSound()) {
                    prevCustomSound = soundSetting.getSound()

                    try {
                        customSound.loadClip(soundSetting.getSound())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                customSound.setVolume(volumeSetting.getValueFloat())
            }
        } else {
            oofSound.setVolume(volumeSetting.getValueFloat())
        }
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
        if ((mc.objectMouseOver != null) and (mc.objectMouseOver.entityHit != null)) {
            if (mc.objectMouseOver.entityHit is EntityLivingBase) {
                target = mc.objectMouseOver.entityHit as EntityLivingBase
            }
        }
    }

    @EventTarget fun onPreMotionUpdate(event: EventMotionUpdate?) {
        if (target != null && !mc.theWorld.loadedEntityList.contains(target) && mc.thePlayer.getDistanceSq(target!!.posX, mc.thePlayer.posY, target!!.posZ) < 100) {
            if (mc.thePlayer.ticksExisted > 3) {
                if (customSoundSetting.isToggled()) {
                    customSound.play()
                } else {
                    oofSound.play()
                }
            }

            target = null
        }
    }

    override fun onEnable() {
        super.onEnable()
        try {
            oofSound.loadClip(ResourceLocation("shindo/audio/oof.wav"))
        } catch (e: Exception) {
        }
    }
}
