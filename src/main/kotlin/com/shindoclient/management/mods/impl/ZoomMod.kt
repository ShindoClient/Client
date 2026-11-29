package com.shindoclient.management.mods.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventZoomFov
import com.shindoclient.events.impl.EventScrollMouse
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import org.lwjgl.input.Keyboard

class ZoomMod : Mod(Icons.ZOOM_IN_24, TranslateText.ZOOM, TranslateText.ZOOM_DESCRIPTION, ModCategory.PLAYER, "optifine", false) {
    private val zoomAnimation = SimpleAnimation()

    private var active = false
    private var lastSensitivity = 0f
    private var currentFactor = 1f

    var wasCinematic: Boolean = false

    private val scrollSetting = BooleanSetting(TranslateText.SCROLL, this, false)
    private val smoothZoomSetting = BooleanSetting(TranslateText.SMOOTH_ZOOM, this, false)

    private val zoomSpeedSetting = NumberSetting(TranslateText.ZOOM_SPEED, this, 14.0, 5.0, 20.0, true)
    private val factorSetting = NumberSetting(TranslateText.ZOOM_FACTOR, this, 4.0, 2.0, 15.0, true)

    private val smoothCameraSetting = BooleanSetting(TranslateText.SMOOTH_CAMERA, this, true)
    private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_C)

    @EventTarget fun onTick(event: EventTick?) {
        if (keybindSetting.isKeyDown()) {
            if (!active) {
                active = true
                lastSensitivity = mc.gameSettings.mouseSensitivity
                resetFactor()
                wasCinematic = this.mc.gameSettings.smoothCamera
                mc.gameSettings.smoothCamera = smoothCameraSetting.isToggled()
                mc.renderGlobal.setDisplayListEntitiesDirty()
            }
        } else if (active) {
            active = false
            setFactor(1f)
            mc.gameSettings.mouseSensitivity = lastSensitivity
            mc.gameSettings.smoothCamera = wasCinematic
        }
    }

    @EventTarget fun onFov(event: EventZoomFov) {
        zoomAnimation.setAnimation(currentFactor, zoomSpeedSetting.getValueFloat().toDouble())

        event.setFov(event.getFov() * (if (smoothZoomSetting.isToggled()) zoomAnimation.getValue() else currentFactor))
    }

    @EventTarget fun onScroll(event: EventScrollMouse) {
        if (active && scrollSetting.isToggled()) {
            event.setCancelled(true)
            if (event.getAmount() < 0) {
                if (currentFactor < 0.98) {
                    currentFactor += 0.03.toFloat()
                }
            } else if (event.getAmount() > 0) {
                if (currentFactor > 0.06) {
                    currentFactor -= 0.03.toFloat()
                }
            }
        }
    }

    fun resetFactor() {
        setFactor(1 / factorSetting.getValueFloat())
    }

    fun setFactor(factor: Float) {
        if (factor != currentFactor) {
            mc.renderGlobal.setDisplayListEntitiesDirty()
        }
        currentFactor = factor
    }
}
