package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventTick
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.impl.mechibes.SoundKey
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.Multithreading
import com.shindoclient.utils.RandomUtils
import com.shindoclient.utils.Sound
import net.minecraft.util.ResourceLocation
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
import java.util.concurrent.ConcurrentHashMap


class MechvibesMod: Mod(Lucide.Keyboard, TranslateText.MECHVIBES, TranslateText.MECHVIBES_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val mouseLeftSound = Sound()
	private val mouseRightSound = Sound()

	private val keyMap = ConcurrentHashMap<Int, SoundKey>()
	private var tempKeyboardVolume = 0f
	private var tempKeyboardMode: String? = null

	private var tempMouseVolume = 0f

	private var mouseLeftPress = false
	private var mouseRightPress = false

	@Volatile private var loaded = false

	private var keyboardSetting = BooleanSetting(TranslateText.KEYBOARD, this, true)
	private var keyTypeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.NK_CREAM, arrayListOf(Option(TranslateText.NK_CREAM), Option(TranslateText.MX_BLUE), Option(TranslateText.MX_SILVER), Option(TranslateText.RAZER_GREEN), Option(TranslateText.HYPERX_AQUA), Option(TranslateText.MX_BLACK), Option(TranslateText.TOPRE_PURPLE)))
	private var keyboardVolumeSetting = NumberSetting(TranslateText.KEYBOARD_VOLUME, this, 0.5, 0.0, 1.0, false)

	private var mouseSetting = BooleanSetting(TranslateText.MOUSE, this, true)
	private var mouseVolumeSetting = NumberSetting(TranslateText.MOUSE_VOLUME, this, 0.5, 0.0, 1.0, false)

	override fun setup() {
		loaded = false
	}

	override fun onEnable() {
		super.onEnable()
		
		val mode = getKeyboardType(keyTypeSetting.getOption())
		tempKeyboardMode = mode
		loadKeyboardSounds(mode.replace("-", "_"))
		loadMouseSounds()
	}

	override fun onDisable() {
		super.onDisable()
		loaded = false
		closeKeyboardSounds()
		mouseLeftSound.close()
		mouseRightSound.close()
	}

	private fun closeKeyboardSounds() {
		for (key in keyMap.values) {
			key.close()
		}
		keyMap.clear()
	}

	@EventTarget
	fun EventTick.onTick() {
		if (loaded) {
			val mode = getKeyboardType(keyTypeSetting.getOption())

			if(mode != tempKeyboardMode) {
				tempKeyboardMode = mode

				loadKeyboardSounds(mode.replace("-", "_"))
			}

			if (tempKeyboardVolume != keyboardVolumeSetting.getValueFloat()) {
				tempKeyboardVolume = keyboardVolumeSetting.getValueFloat()

				for (map in keyMap.entries) {
					map.value.setVolume(tempKeyboardVolume)
				}
			}

			if (tempMouseVolume != mouseVolumeSetting.getValueFloat()) {
				tempMouseVolume = mouseVolumeSetting.getValueFloat()

				mouseLeftSound.setVolume(tempMouseVolume)
				mouseRightSound.setVolume(tempMouseVolume)
			}


			for ((key, value) in keyMap) {
				if (value.isPressed() && !Keyboard.isKeyDown(key!!)) {
					value.setPressed(false)
				}
			}

			if (keyboardSetting.isToggled()) {
				for (keyCode in 0..255) {
					if (Keyboard.isKeyDown(keyCode)) {
						val key = keyMap[keyCode]
						if (key != null) {
							if (!key.isPressed()) {
								key.play()
								key.setPressed(true)
							}

							continue
						}
					}
				}
			}

			if (mouseSetting.isToggled()) {
				if (Mouse.isButtonDown(0) && !mouseLeftPress) {
					mouseLeftPress = true
					mouseLeftSound.play()
				}

				if (!Mouse.isButtonDown(0) && mouseLeftPress) {
					mouseLeftPress = false
				}

				if (Mouse.isButtonDown(1) && !mouseRightPress) {
					mouseRightPress = true
					mouseRightSound.play()
				}

				if (!Mouse.isButtonDown(1) && mouseRightPress) {
					mouseRightPress = false
				}
			}
		}
	}

	private fun putKey(keyCode: Int, newKey: SoundKey) {
		val previous = keyMap.put(keyCode, newKey)
		if (previous != null) {
			previous.close()
		}
	}

	private fun loadKeyboardSounds(type: String) {
		Multithreading.runAsync {
			for (keyCode in 0..255) {
				if(!this.isToggled()) {
					return@runAsync;
				}

				if (keyCode == Keyboard.KEY_TAB) {
					putKey(Keyboard.KEY_TAB, SoundKey(type, "tab"))
					continue
				}

				if (keyCode == 14) {
					putKey(14, SoundKey(type, "backspace"))
					continue
				}

				if (keyCode == 58) {
					putKey(58, SoundKey(type, "capslock"))
					continue
				}

				if (keyCode == 28) {
					putKey(28, SoundKey(type, "enter"))
					continue
				}

				if (keyCode == Keyboard.KEY_SPACE) {
					putKey(Keyboard.KEY_SPACE, SoundKey(type, "space"))
					continue
				}

				if (keyCode == Keyboard.KEY_LSHIFT) {
					putKey(Keyboard.KEY_LSHIFT, SoundKey(type, "shift"))
					continue
				}

				if (keyCode == Keyboard.KEY_RSHIFT) {
					putKey(Keyboard.KEY_RSHIFT, SoundKey(type, "shift"))
					continue
				}

				putKey(keyCode, SoundKey(type, java.lang.String.valueOf(RandomUtils.getRandomInt(1, 5))))
			}
		}
	}

	private fun getKeyboardType(option: Option): String {
		if (option.getTranslate() == TranslateText.NK_CREAM) {
			return "nk-cream"
		}

		if (option.getTranslate() == TranslateText.MX_BLUE) {
			return "mx-blue"
		}

		if (option.getTranslate() == TranslateText.MX_SILVER) {
			return "mx-silver"
		}

		if (option.getTranslate() == TranslateText.RAZER_GREEN) {
			return "razer-green"
		}

		if (option.getTranslate() == TranslateText.HYPERX_AQUA) {
			return "hyperX-aqua"
		}

		if (option.getTranslate() == TranslateText.MX_BLACK) {
			return "mx-black"
		}

		if (option.getTranslate() == TranslateText.TOPRE_PURPLE) {
			return "topre-purple"
		}

		return "nk-cream"
	}

	private fun loadMouseSounds() {
		Multithreading.runAsync {
			try {
				mouseLeftSound.loadClip(ResourceLocation("shindo/mechvibes/mouse.wav"))
				mouseRightSound.loadClip(ResourceLocation("shindo/mechvibes/mouse.wav"))
			} catch (e: Exception) {
				ShindoLogger.error("An error occurred while loading mouse sounds", e)
			}
			loaded = true
		}
	}
}
