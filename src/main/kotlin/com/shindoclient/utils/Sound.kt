package com.shindoclient.utils

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.mods.impl.InternalSettingsMod.Companion.getInstance
import net.minecraft.client.Minecraft
import net.minecraft.util.ResourceLocation
import paulscode.sound.codecs.CodecJOrbis
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.URL
import java.net.URLConnection
import java.net.URLStreamHandler
import java.util.concurrent.Executors
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.FloatControl
import kotlin.math.log10

/** Plays WAV (Java Sound) and OGG Vorbis (JOrbis, bundled with Minecraft) sounds. */
@Suppress("unused")
object Sound {
	private const val ASSET_ROOT = "assets/minecraft/"
	private const val MAX_VOICES = 4
	private const val MIN_VOLUME = 0.0001f

	private class Pcm(val format: AudioFormat, val data: ByteArray)

	private class Voices(val pcm: Pcm) {
		val clips = ArrayList<Clip>(MAX_VOICES)
	}


	private val uiExecutor = Executors.newSingleThreadExecutor { task ->
		Thread(task, "Shindo-Sound").apply { isDaemon = true }
	}

	private val uiCache = HashMap<String, Voices>()
	private val brokenSounds = HashSet<String>()

	@Volatile
	private var clip: Clip? = null

	@Throws(Exception::class)
	fun loadClip(location: ResourceLocation?) {
		close()
		requireNotNull(location) { "Sound location is null" }
		val resource = Minecraft.getMinecraft().resourceManager.getResource(location)
		replaceClip(openClip(resource.inputStream.use { decode(it) }))
	}

	@Throws(Exception::class)
	fun loadClip(file: File?) {
		close()
		requireNotNull(file) { "Sound file is null" }
		replaceClip(openClip(file.inputStream().use { decode(it) }))
	}

	@Synchronized
	fun play() {
		val current = clip ?: return
		restart(current)
	}

	@Synchronized
	fun setVolume(volume: Float) {
		val current = clip ?: return
		if (volume.isNaN() || !current.isControlSupported(FloatControl.Type.MASTER_GAIN)) return

		val gain = current.getControl(FloatControl.Type.MASTER_GAIN) as FloatControl
		val decibels = 20f * log10(volume.coerceAtLeast(MIN_VOLUME))
		gain.value = decibels.coerceIn(gain.minimum, gain.maximum)
	}

	@Synchronized
	fun close() {
		clip?.let { closeQuietly(it) }
		clip = null
	}

	fun getClip(): Clip? = clip

	@JvmStatic
	fun play(location: String?, uiSound: Boolean) {
		if (location.isNullOrEmpty()) return
		if (uiSound && !getInstance().getSoundsUISetting().isToggled()) return
		uiExecutor.execute { playCached(location) }
	}

	@Synchronized
	private fun replaceClip(newClip: Clip) {
		close()
		clip = newClip
	}

	private fun playCached(location: String) {
		if (location in brokenSounds) return

		try {
			val voices = uiCache[location] ?: loadVoices(location).also { uiCache[location] = it }
			var voice = voices.clips.firstOrNull { !it.isRunning }
			if (voice == null) {
				voice = if (voices.clips.size < MAX_VOICES) {
					openClip(voices.pcm)
				} else {
					voices.clips.removeAt(0)
				}
				voices.clips.add(voice)
			}
			restart(voice)
		} catch (e: Exception) {
			brokenSounds.add(location)
			uiCache.remove(location)?.clips?.forEach { closeQuietly(it) }
			ShindoLogger.error("Failed to play sound: $location", e)
		}
	}

	private fun loadVoices(location: String): Voices {
		val stream = Sound::class.java.classLoader.getResourceAsStream(ASSET_ROOT + location)
				?: throw IOException("Sound not found: $location")
		return Voices(stream.use { decode(it) })
	}

	private fun restart(target: Clip) {
		target.stop()
		target.framePosition = 0
		target.start()
	}

	private fun openClip(pcm: Pcm): Clip {
		val newClip = AudioSystem.getClip()
		try {
			val frameSize = pcm.format.frameSize.coerceAtLeast(1)
			newClip.open(pcm.format, pcm.data, 0, pcm.data.size - pcm.data.size % frameSize)
		} catch (e: Exception) {
			newClip.close()
			throw e
		}
		return newClip
	}

	private fun closeQuietly(target: Clip) {
		try {
			target.stop()
			target.close()
		} catch (e: Exception) {
			ShindoLogger.error("Failed to close sound clip", e)
		}
	}

	private fun decode(input: InputStream): Pcm {
		val stream = BufferedInputStream(input)
		val header = ByteArray(4)
		stream.mark(header.size)
		DataInputStream(stream).readFully(header)
		stream.reset()

		if (String(header, Charsets.US_ASCII) == "OggS") {
			return decodeOgg(stream.readBytes())
		}
		return AudioSystem.getAudioInputStream(stream).use { Pcm(it.format, it.readBytes()) }
	}

	private fun decodeOgg(encoded: ByteArray): Pcm {
		val url = URL(null, "memory:sound.ogg", object : URLStreamHandler() {
			override fun openConnection(target: URL): URLConnection = object : URLConnection(target) {
				override fun connect() {}

				override fun getInputStream(): InputStream = ByteArrayInputStream(encoded)
			}
		})

		val codec = CodecJOrbis()
		try {
			if (!codec.initialize(url)) throw IOException("Invalid OGG Vorbis data")
			val buffer = codec.readAll() ?: throw IOException("Failed to decode OGG Vorbis data")
			return Pcm(buffer.audioFormat, buffer.audioData)
		} finally {
			codec.cleanup()
		}
	}
}