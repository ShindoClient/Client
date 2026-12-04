package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventCameraRotation
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.impl.EventPlayerHeadRotation
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.util.MathHelper
import org.lwjgl.input.Keyboard
import java.util.*

class FreelookMod: Mod(Lucide.CAMERA_SWITCH_24, TranslateText.FREELOOK, TranslateText.FREELOOK_DESCRIPTION, ModCategory.PLAYER, "perspectivemod", true) {
	private var active = false
	private var yaw = 0f
	private var pitch = 0f
	private var previousPerspective = 0
	private var toggled = false

	private val invertYawSetting = BooleanSetting(TranslateText.INVERT_YAW, this, false)
	private val invertPitchSetting = BooleanSetting(TranslateText.INVERT_PITCH, this, false)
	private val modeSetting = ComboSetting(TranslateText.MODE, this, TranslateText.KEYDOWN, ArrayList<Option?>(Arrays.asList<Option?>(Option(TranslateText.TOGGLE), Option(TranslateText.KEYDOWN))))
	private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_V)

	@EventTarget
	fun onTick(event: EventTick?) {
		val mode = modeSetting.getOption()

		if (mode.getTranslate() == TranslateText.KEYDOWN) {
			if (keybindSetting.isKeyDown()) {
				start()
			} else {
				stop()
			}
		}

		if (mode.getTranslate() == TranslateText.TOGGLE) {
			if (toggled) {
				start()
			} else {
				stop()
			}
		}
	}

	@EventTarget
	fun onKey(event: EventKey) {
		val mode = modeSetting.getOption()

		if (mode.getTranslate() == TranslateText.TOGGLE) {
			if (keybindSetting.isKeyDown()) {
				toggled = !toggled
			}
		}

		if (event.keyCode == mc.gameSettings.keyBindTogglePerspective.keyCode) {
			toggled = false
		}
	}

	@EventTarget
	fun onCameraRotation(event: EventCameraRotation) {
		if (active) {
			event.yaw = yaw
			event.pitch = pitch
		}
	}

	@EventTarget
	fun onPlayerHeadRotation(event: EventPlayerHeadRotation) {
		if (active) {
			var yaw = event.yaw
			var pitch = event.pitch
			event.isCancelled = true
			pitch = -pitch

			if (!invertPitchSetting.isToggled()) {
				pitch = -pitch
			}

			if (invertYawSetting.isToggled()) {
				yaw = -yaw
			}

			this.yaw += yaw * 0.15f
			this.pitch = MathHelper.clamp_float(this.pitch + (pitch * 0.15f), -90f, 90f)
			mc.renderGlobal.setDisplayListEntitiesDirty()
		}
	}

	private fun start() {
		if (!active) {
			active = true
			previousPerspective = mc.gameSettings.thirdPersonView
			mc.gameSettings.thirdPersonView = 3
			val renderView = mc.renderViewEntity
			yaw = renderView.rotationYaw
			pitch = renderView.rotationPitch
		}
	}

	private fun stop() {
		if (active) {
			active = false
			mc.gameSettings.thirdPersonView = previousPerspective
			mc.renderGlobal.setDisplayListEntitiesDirty()
		}
	}
}
