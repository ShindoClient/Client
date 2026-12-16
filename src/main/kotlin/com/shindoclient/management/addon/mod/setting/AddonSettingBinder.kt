package com.shindoclient.management.addon.mod.setting

import com.shindoclient.addon.api.module.Module
import com.shindoclient.addon.api.setting.BooleanSetting as ApiBoolean
import com.shindoclient.addon.api.setting.ColorSetting as ApiColor
import com.shindoclient.addon.api.setting.KeybindSetting as ApiKeybind
import com.shindoclient.addon.api.setting.ModeSetting as ApiMode
import com.shindoclient.addon.api.setting.NumberSetting as ApiNumber
import com.shindoclient.addon.api.setting.TextSetting as ApiText
import com.shindoclient.management.addon.text.AddonText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.awt.Color
import java.util.function.Consumer
import java.util.function.Supplier

/**
 * Creates the client setting behind each API setting. The client object is the single source of truth:
 * the mod menu and the profiles write to it, the addon reads through it.
 */
internal object AddonSettingBinder {
	fun bind(mod: Mod, modKey: String, module: Module) {
		for (setting in module.settings()) {
			val key = "$modKey.${setting.id()}"
			val label = AddonText(key, setting.name())

			when (setting) {
				is ApiBoolean -> bindBoolean(mod, label, setting)
				is ApiNumber -> bindNumber(mod, label, setting)
				is ApiMode -> bindMode(mod, label, key, setting)
				is ApiKeybind -> bindKeybind(mod, label, setting)
				is ApiText -> bindText(mod, label, setting)
				is ApiColor -> bindColor(mod, label, setting)
			}
		}
	}

	private fun bindBoolean(mod: Mod, label: AddonText, setting: ApiBoolean) {
		val client = BooleanSetting(label, mod, setting.defaultValue())
		setting.hostBind(Supplier { client.isToggled() }, Consumer { client.setToggled(it) })
	}

	private fun bindNumber(mod: Mod, label: AddonText, setting: ApiNumber) {
		val client = NumberSetting(label, mod, setting.defaultValue(), setting.min(), setting.max(), setting.isInteger)
		setting.hostBind(Supplier { client.getValue() }, Consumer { client.setValue(it) })
	}

	private fun bindMode(mod: Mod, label: AddonText, key: String, setting: ApiMode) {
		val options = ArrayList(setting.modes().map { Option(AddonText("$key.$it", it)) })
		val client = ComboSetting(label, mod, AddonText("$key.${setting.defaultValue()}", setting.defaultValue()), options)
		setting.hostBind(
			Supplier { client.getOption().getName() },
			Consumer { client.setOption(client.getOptionByNameKey("$key.$it")) },
		)
	}

	private fun bindKeybind(mod: Mod, label: AddonText, setting: ApiKeybind) {
		val client = KeybindSetting(label, mod, setting.defaultValue())
		setting.hostBind(Supplier { client.getKeyCode() }, Consumer { client.setKeyCode(it) })
	}

	private fun bindText(mod: Mod, label: AddonText, setting: ApiText) {
		val client = TextSetting(label, mod, setting.defaultValue())
		setting.hostBind(Supplier { client.getText() }, Consumer { client.setText(it) })
	}

	private fun bindColor(mod: Mod, label: AddonText, setting: ApiColor) {
		val client = ColorSetting(label, mod, Color(setting.defaultValue(), true), true)
		setting.hostBind(Supplier { client.getColor().rgb }, Consumer { client.setColor(Color(it, true)) })
	}
}
