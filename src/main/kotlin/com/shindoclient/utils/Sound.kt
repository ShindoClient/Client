package com.shindoclient.utils

import com.shindoclient.management.mods.impl.InternalSettingsMod.Companion.getInstance
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import java.io.BufferedInputStream
import java.io.File
import java.net.URL
import javax.sound.sampled.*
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min


@Suppress("unused")
class Sound {
	private val mc: Minecraft = Minecraft.getMinecraft()
	private var clip: Clip? = null

	@Throws(Exception::class)
	fun loadClip(location: ResourceLocation?) {
		close()
		val newClip = AudioSystem.getClip()
		try {
			mc.resourceManager.getResource(location).inputStream.use { raw ->
				BufferedInputStream(raw).use { buffered ->
					AudioSystem.getAudioInputStream(buffered).use { audioStream ->
						newClip.open(audioStream)
					}
				}
			}
		} catch (e: Exception) {
			newClip.close()
			throw e
		}
		clip = newClip
	}

	@Throws(Exception::class)
	fun loadClip(file: File?) {
		close()
		val newClip = AudioSystem.getClip()
		try {
			AudioSystem.getAudioInputStream(file).use { audioStream ->
				newClip.open(audioStream)
			}
		} catch (e: Exception) {
			newClip.close()
			throw e
		}
		clip = newClip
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
		val clamped = max(volume, 0.0001f)
		var dB = (ln(clamped.toDouble()) / ln(10.0) * 20.0).toFloat()
		dB = max(gainControl.minimum, min(gainControl.maximum, dB))
		gainControl.setValue(dB)
	}

	fun close() {
		if (clip != null) {
			try {
				clip!!.stop()
				clip!!.close()
			} catch (ignored: Exception) {
			}
			clip = null
		}
	}

	fun getClip(): Clip? {
		return clip
	}

	companion object {
		@JvmStatic
		fun play(location: String?, uiSound: Boolean) {
			if (uiSound && !getInstance().getSoundsUISetting().isToggled()) return
			val diskPath: URL? = Sound::class.java.getClassLoader().getResource("assets/minecraft/$location")
			if (diskPath != null) {
				try {
					val clip = AudioSystem.getClip()
					val audioInputStream: AudioInputStream = AudioSystem.getAudioInputStream(diskPath)
					clip.open(audioInputStream)
					clip.addLineListener(LineListener { event: LineEvent? ->
						if (event!!.type === LineEvent.Type.STOP) {
							clip.close()
							try {
								audioInputStream.close()
							} catch (ignored: Exception) {
							}
						}
					})
					clip.start()
				} catch (ignored: Exception) {
				}
			}
		}
	}
}
