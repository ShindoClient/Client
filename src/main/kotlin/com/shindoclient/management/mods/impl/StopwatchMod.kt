package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.TimerUtils
import org.lwjgl.input.Keyboard
import java.text.DecimalFormat

class StopwatchMod: SimpleHUDMod(Lucide.Timer, TranslateText.STOPWATCH, TranslateText.STOPWATCH_DESCRIPTION, "", false) {
	private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

	private val keybindSetting = KeybindSetting(TranslateText.KEYBIND, this, Keyboard.KEY_P)

	private val timer: TimerUtils = TimerUtils()
	private var pressCount = 0
	private var currentTime = 0f
	private val timeFormat = DecimalFormat("0.00")

	@EventTarget
	fun onRenderNVG(event: EventNVG?) {
		this.draw()
	}

	@EventTarget
	fun onTick(event: EventTick?) {
		when (pressCount) {
			0 -> timer.reset()
			1 -> currentTime = (timer.getElapsedTime() / 1000f)
			else -> if (pressCount >= 3) {
				timer.reset()
				currentTime = 0f
				pressCount = 0
			}
		}
	}

	@EventTarget
	fun onKey(event: EventKey) {
		if (event.keyCode == keybindSetting.getKeyCode()) {
			pressCount++
			if (pressCount == 1) {
				timer.reset()
			} else if (pressCount >= 3) {
				timer.reset()
				currentTime = 0f
				pressCount = 0
			}
		}
	}

	override fun getText(): String {
		return timeFormat.format(currentTime.toDouble()) + " s"
	}

	override fun getIcon(): String? {
		return if (iconSetting.isToggled()) Lucide.Watch else null
	}

	override fun onEnable() {
		super.onEnable()

		timer.reset()

		pressCount = 0
		currentTime = 0f
	}
}
