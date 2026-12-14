package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.settings.KeyBinding
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse

class ToggleSprintMod: SimpleHUDMod(Lucide.PersonRunning, TranslateText.TOGGLE_SPRINT, TranslateText.TOGGLE_SPRINT_DESCRIPTION, "", false) {
	private val hudSetting = BooleanSetting(TranslateText.HUD, this, true)
	private val alwaysSetting = BooleanSetting(TranslateText.ALWAYS, this, false)

	private var startTime: Long = 0
	private var wasDown = false

	private lateinit var state: State

	override fun setup() {
		state = State.WALK
	}

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		if (hudSetting.isToggled()) {
			this.draw()
		}

		this.setDraggable(hudSetting.isToggled())
	}

	@EventTarget
	fun onUpdate(event: EventUpdate?) {
		KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.keyCode, state == State.HELD || state == State.TOGGLED || alwaysSetting.isToggled())
	}

	@EventTarget
	fun onTick(event: EventTick?) {
		if (mc.thePlayer == null) {
			return
		}

		val keyCode = mc.gameSettings.keyBindSprint.keyCode
		val down: Boolean
		if (keyCode < 0) {
			val button = keyCode + 100
			down = button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button)
		} else {
			down = keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(keyCode)
		}

		if (alwaysSetting.isToggled() || mc.currentScreen != null) {
			return
		}

		if (down) {
			if (!wasDown) {
				startTime = System.currentTimeMillis()

				state = if (state == State.TOGGLED) {
					State.HELD
				} else {
					State.TOGGLED
				}
			} else if ((System.currentTimeMillis() - startTime) > 250) {
				state = State.HELD
			}
		} else if (state == State.HELD && mc.thePlayer.isSprinting) {
			state = State.VANILLA
		} else if ((state == State.VANILLA || state == State.HELD) && !mc.thePlayer.isSprinting) {
			state = State.WALK
		}

		wasDown = down
	}

	override fun getText(): String {
		val prefix = "Sprinting"

		if (alwaysSetting.isToggled()) {
			return "$prefix (Always)"
		}

		if (state == State.WALK) {
			return "Walking"
		}

		return prefix + " (" + state.tName + ")"
	}

	enum class State {
		WALK("Walking"), VANILLA("Vanilla"), HELD("Key Held"), TOGGLED("Toggled");

		internal var tName: String

		constructor(tName: String) {
			this.tName = tName
		}
	}
}
