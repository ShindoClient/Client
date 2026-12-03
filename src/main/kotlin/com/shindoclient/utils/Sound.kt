package com.shindoclient.utils

import net.minecraft.client.Minecraft
import com.shindoclient.management.mods.impl.InternalSettingsMod
import net.minecraft.util.ResourceLocation
import java.io.BufferedInputStream
import java.io.File
import java.lang.Exception
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import javax.sound.sampled.LineEvent
import javax.sound.sampled.LineListener
import kotlin.math.ln

@Suppress("unused")
class Sound {
    private val mc: Minecraft = Minecraft.getMinecraft()
    var clip: Clip? = null
        private set

    @Throws(Exception::class) fun loadClip(location: ResourceLocation?) {
        clip = AudioSystem.getClip()
        clip!!.open(AudioSystem.getAudioInputStream(BufferedInputStream(mc.resourceManager.getResource(location).inputStream)))
    }

    @Throws(Exception::class) fun loadClip(file: File?) {
        clip = AudioSystem.getClip()
        clip!!.open(AudioSystem.getAudioInputStream(file))
    }

    fun play() {
        if (clip != null) {
            clip!!.stop()
            clip!!.framePosition = 0
            clip!!.start()
        }
    }

    fun setVolume(volume: Float) {
        if (clip == null) {
            return
        }

        val gainControl = clip!!.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl

        val dB = (ln(volume.toDouble()) / ln(10.0) * 20.0).toFloat()
        gainControl.setValue(dB)
    }

    companion object {
        @JvmStatic fun play(location: String?, uiSound: Boolean) {
            if (uiSound && !InternalSettingsMod.getInstance().getSoundsUISetting().isToggled()) return
            val diskPath = Sound::class.java.getClassLoader().getResource("assets/minecraft/$location")
            if (diskPath != null) {
                try {
                    val clip = AudioSystem.getClip()
                    val audioInputStream = AudioSystem.getAudioInputStream(diskPath)
                    clip.open(audioInputStream)
                    clip.start()

                    clip.addLineListener(LineListener { event: LineEvent? ->
                        if (event!!.type === LineEvent.Type.STOP) {
                            clip.close()
                            try {
                                audioInputStream.close()
                            } catch (ignored: Exception) {
                            }
                        }
                    })
                } catch (ignored: Exception) {
                }
            }
        }
    }
}
