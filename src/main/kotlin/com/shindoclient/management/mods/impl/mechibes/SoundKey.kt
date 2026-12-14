package com.shindoclient.management.mods.impl.mechibes

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.utils.Sound
import net.minecraft.util.ResourceLocation


class SoundKey {
	private var sound: Sound?
	private var pressed: Boolean
	private var lastPressKey: Int

	constructor(mode: String, key: String) {
		sound = Sound
		try {
			sound?.loadClip(ResourceLocation("shindo/mechvibes/$mode/$key.wav"))
		} catch (e: Exception) {
			ShindoLogger.error("Failed load sound", e)
		}

		this.pressed = false
		lastPressKey = 0
	}

	fun play() {
		sound?.play()
	}

	fun setVolume(volume: Float) {
		sound?.setVolume(volume)
	}

	fun close() {
		sound?.close()
	}

	fun isPressed(): Boolean {
		return pressed
	}

	fun setPressed(pressed: Boolean) {
		this.pressed = pressed
	}

	fun getLastPressKey(): Int {
		return lastPressKey
	}

	fun setLastPressKey(lastPressKey: Int) {
		this.lastPressKey = lastPressKey
	}
}
