package com.shindoclient.management.mods.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
import java.awt.Color

class KeystrokesMod: HUDMod(Lucide.Keyboard, TranslateText.KEYSTROKES, TranslateText.KEYSTROKES_DESCRIPTION, "", false) {
	private val spaceSetting = BooleanSetting(TranslateText.SPACE, this, true)
	private val unmarkedSetting = BooleanSetting(TranslateText.UNMARKED, this, false)

	private val animations = arrayOfNulls<SimpleAnimation>(5)

	init {
		for (i in 0..4) {
			animations[i] = SimpleAnimation()
		}
	}

	private fun isKeyBindDown(keyCode: Int): Boolean {
		if (keyCode < 0) {
			val button = keyCode + 100
			return button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button)
		}
		return keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(keyCode)
	}

	private fun getKeyDisplayName(keyCode: Int): String {
		if (keyCode < 0) {
			val button = keyCode + 100
			val name = if (button >= 0) Mouse.getButtonName(button) else null
			return name ?: ("M" + (button + 1))
		}
		val name = if (keyCode > 0 && keyCode < Keyboard.KEYBOARD_SIZE) Keyboard.getKeyName(keyCode) else null
		return name ?: ""
	}

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		val openGui = mc.currentScreen != null

		animations[0]!!.setAnimation(if (!openGui && isKeyBindDown(mc.gameSettings.keyBindForward.keyCode)) 1.0f else 0.0f, 16.0)
		animations[1]!!.setAnimation(if (!openGui && isKeyBindDown(mc.gameSettings.keyBindLeft.keyCode)) 1.0f else 0.0f, 16.0)
		animations[2]!!.setAnimation(if (!openGui && isKeyBindDown(mc.gameSettings.keyBindBack.keyCode)) 1.0f else 0.0f, 16.0)
		animations[3]!!.setAnimation(if (!openGui && isKeyBindDown(mc.gameSettings.keyBindRight.keyCode)) 1.0f else 0.0f, 16.0)
		animations[4]!!.setAnimation(if (!openGui && isKeyBindDown(mc.gameSettings.keyBindJump.keyCode)) 1.0f else 0.0f, 16.0)

		// W
		this.drawBackground(32f, 0f, 28f, 28f)

		// A
		this.drawBackground(0f, 32f, 28f, 28f)

		// S
		this.drawBackground(32f, 32f, 28f, 28f)

		// D
		this.drawBackground(64f, 32f, 28f, 28f)

		// W
		this.save()
		this.scale(32f, 0f, 28f, 28f, animations[0]!!.value)
		this.drawHighlight(32f, 0f, 28f, 28f, 6f, this.getFontColor((120 * animations[0]!!.value).toInt()))
		this.restore()

		// A
		this.save()
		this.scale(0f, 32f, 28f, 28f, animations[1]!!.value)
		this.drawHighlight(0f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[1]!!.value).toInt()))
		this.restore()

		// S
		this.save()
		this.scale(32f, 32f, 28f, 28f, animations[2]!!.value)
		this.drawHighlight(32f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[2]!!.value).toInt()))
		this.restore()

		// D
		this.save()
		this.scale(64f, 32f, 28f, 28f, animations[3]!!.value)
		this.drawHighlight(64f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[3]!!.value).toInt()))
		this.restore()

		if (!unmarkedSetting.isToggled()) {
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindForward.keyCode), (32 + (28 / 2)).toFloat(), ((28 / 2) + 1).toFloat(), 12f, getHudFont(1))
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindLeft.keyCode), (0 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindBack.keyCode), (32 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
			this.drawCenteredText(getKeyDisplayName(mc.gameSettings.keyBindRight.keyCode), (64 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
		}

		if (spaceSetting.isToggled()) {
			this.drawBackground(0f, 64f, ((28 * 3) + 8).toFloat(), 22f)

			this.save()
			this.scale(0f, 64f, ((28 * 3) + 8).toFloat(), 22f, animations[4]!!.value)
			this.drawHighlight(0f, 64f, ((28 * 3) + 8).toFloat(), 22f, 6f, this.getFontColor((120 * animations[4]!!.value).toInt()))
			this.restore()

			if (!unmarkedSetting.isToggled()) {
				this.drawRoundedRect(10f, 74f, ((26 * 3) - 6).toFloat(), 2f, 1f)
			}
		}

		this.setWidth(28 * 3 + 8)
		this.setHeight(if (spaceSetting.isToggled()) 64 + 22 else 32 + 28)
	}

	private fun drawHighlight(addX: Float, addY: Float, width: Float, height: Float, radius: Float, color: Color) {
		val rect = InternalSettingsMod.getInstance().getModThemeSetting().getOption().getTranslate() == TranslateText.RECT
		if (!rect) this.drawRoundedRect(addX, addY, width, height, radius, color) else this.drawRect(addX, addY, width, height, color)
	}
}
