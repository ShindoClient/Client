package com.shindoclient.management.mods.impl.mechibes

import com.shindoclient.utils.Sound
import com.shindoclient.logger.ShindoLogger
import net.minecraft.util.ResourceLocation
import java.lang.Exception

class SoundKey(mode: String?, key: String?) {
    private val sound: Sound
    var isPressed: Boolean
    var lastPressKey: Int

    init {
        sound = Sound()
        try {
            sound.loadClip(ResourceLocation("shindo/mechvibes/" + mode + "/" + key + ".wav"))
        } catch (e: Exception) {
            ShindoLogger.error("Failed load sound", e)
        }

        this.isPressed = false
        lastPressKey = 0
    }

    fun play() {
        sound.play()
    }

    fun setVolume(volume: Float) {
        sound.setVolume(volume)
    }
}
