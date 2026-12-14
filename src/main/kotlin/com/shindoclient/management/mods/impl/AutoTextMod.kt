package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import org.lwjgl.input.Keyboard

class AutoTextMod: Mod(Lucide.Type, TranslateText.AUTO_TEXT, TranslateText.AUTO_TEXT_DESCRIPTION, ModCategory.PLAYER, "messagetexthotkeymacro", false) {
	private val text1KeybindSetting = KeybindSetting(TranslateText.TEXT_1_KEY, this, Keyboard.KEY_NONE)
	private val text1Setting = TextSetting(TranslateText.TEXT_1, this, "")
	private val text2KeybindSetting = KeybindSetting(TranslateText.TEXT_2_KEY, this, Keyboard.KEY_NONE)
	private val text2Setting = TextSetting(TranslateText.TEXT_2, this, "")
	private val text3KeybindSetting = KeybindSetting(TranslateText.TEXT_3_KEY, this, Keyboard.KEY_NONE)
	private val text3Setting = TextSetting(TranslateText.TEXT_3, this, "")

	@EventTarget
	fun EventKey.onKey() {
		val keyCode: Int = this.keyCode
		if (keyCode == Keyboard.KEY_NONE || mc.thePlayer == null) {
			return
		}

		if (keyCode == text1KeybindSetting.getKeyCode() && text1Setting.getText().isNotEmpty()) {
			mc.thePlayer.sendChatMessage(text1Setting.getText())
		}

		if (keyCode == text2KeybindSetting.getKeyCode() && text2Setting.getText().isNotEmpty()) {
			mc.thePlayer.sendChatMessage(text2Setting.getText())
		}

		if (keyCode == text3KeybindSetting.getKeyCode() && text3Setting.getText().isNotEmpty()) {
			mc.thePlayer.sendChatMessage(text3Setting.getText())
		}
	}
}
