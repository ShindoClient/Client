package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.utils.Multithreading
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.Sound
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.mods.impl.mechibes.SoundKey
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.utils.RandomUtils
import net.minecraft.util.ResourceLocation
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
import java.lang.Exception
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap

class MechvibesMod : Mod(Icons.DESKTOP_KEYBOARD_24, TranslateText.MECHVIBES, TranslateText.MECHVIBES_DESCRIPTION, ModCategory.OTHER, "", false) {
    private val mouseLeftSound = Sound()
    private val mouseRightSound = Sound()

    private val keyMap = HashMap<Int?, SoundKey>()
    private var tempKeyboardVolume = 0f
    private var tempKeyboardMode: String? = null

    private var tempMouseVolume = 0f

    private var mouseLeftPress = false
    private var mouseRightPress = false

    private var loaded = false

    private val keyboardSetting = BooleanSetting(TranslateText.KEYBOARD, this, true)
    private val keyTypeSetting = ComboSetting(TranslateText.TYPE, this, TranslateText.NK_CREAM, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.NK_CREAM), Option(TranslateText.MX_BLUE),
        Option(TranslateText.MX_SILVER), Option(TranslateText.RAZER_GREEN),
        Option(TranslateText.HYPERX_AQUA), Option(TranslateText.MX_BLACK), Option(TranslateText.TOPRE_PURPLE))))
    private val keyboardVolumeSetting = NumberSetting(TranslateText.KEYBOARD_VOLUME, this, 0.5, 0.0, 1.0, false)

    private val mouseSetting = BooleanSetting(TranslateText.MOUSE, this, true)
    private val mouseVolumeSetting = NumberSetting(TranslateText.MOUSE_VOLUME, this, 0.5, 0.0, 1.0, false)

    override fun setup() {
        loaded = false
    }

    override fun onEnable() {
        super.onEnable()

        loadKeyboardSounds(getKeyboardType(keyTypeSetting.getOption()).replace("-", "_"))
        loadMouseSounds()
    }

    @EventTarget fun onTick(event: EventTick?) {
        if (loaded) {
            val mode = getKeyboardType(keyTypeSetting.getOption())

            if (tempKeyboardMode !== mode) {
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

            for (map in keyMap.entries) {
                if (map.value.isPressed() && !Keyboard.isKeyDown(map.key!!)) {
                    map.value.setPressed(false)
                }
            }

            if (keyboardSetting.isToggled()) {
                for (keyCode in 0..255) {
                    if (Keyboard.isKeyDown(keyCode)) {
                        if (keyMap.get(keyCode) != null) {
                            val key: SoundKey = keyMap.get(keyCode)!!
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

    private fun loadKeyboardSounds(type: String) {
        Multithreading.runAsync(Runnable {
            for (keyCode in 0..255) {
                if (keyCode == Keyboard.KEY_TAB) {
                    keyMap.put(Keyboard.KEY_TAB, SoundKey(type, "tab"))
                    continue
                }

                if (keyCode == 14) {
                    keyMap.put(14, SoundKey(type, "backspace"))
                    continue
                }

                if (keyCode == 58) {
                    keyMap.put(58, SoundKey(type, "capslock"))
                    continue
                }

                if (keyCode == 28) {
                    keyMap.put(28, SoundKey(type, "enter"))
                    continue
                }

                if (keyCode == Keyboard.KEY_SPACE) {
                    keyMap.put(Keyboard.KEY_SPACE, SoundKey(type, "space"))
                    continue
                }

                if (keyCode == Keyboard.KEY_LSHIFT) {
                    keyMap.put(Keyboard.KEY_LSHIFT, SoundKey(type, "shift"))
                    continue
                }

                if (keyCode == Keyboard.KEY_RSHIFT) {
                    keyMap.put(Keyboard.KEY_RSHIFT, SoundKey(type, "shift"))
                    continue
                }

                keyMap.put(keyCode, SoundKey(type, RandomUtils.getRandomInt(1, 5).toString()))
            }
        })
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
        Multithreading.runAsync(Runnable {
            try {
                mouseLeftSound.loadClip(ResourceLocation("shindo/mechvibes/mouse.wav"))
                mouseRightSound.loadClip(ResourceLocation("shindo/mechvibes/mouse.wav"))
            } catch (e: Exception) {
            }
            loaded = true
        })
    }
}
