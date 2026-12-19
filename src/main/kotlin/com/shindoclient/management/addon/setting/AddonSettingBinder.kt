package com.shindoclient.management.addon.setting

import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.addon.text.AddonText
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.awt.Color
import com.shindoclient.addon.api.setting.BooleanSetting as ApiBoolean
import com.shindoclient.addon.api.setting.ColorSetting as ApiColor
import com.shindoclient.addon.api.setting.KeybindSetting as ApiKeybind
import com.shindoclient.addon.api.setting.ModeSetting as ApiMode
import com.shindoclient.addon.api.setting.NumberSetting as ApiNumber
import com.shindoclient.addon.api.setting.TextSetting as ApiText

internal object AddonSettingBinder {
	fun bind(owner: SettingOwner, moduleKey: String, module: Module) {
		for (setting in module.settings()) {
			val key = "$moduleKey.${setting.id()}"
			val label = AddonText(key, setting.name())

			when (setting) {
				is ApiBoolean -> bindBoolean(owner, label, setting)
				is ApiNumber -> bindNumber(owner, label, setting)
				is ApiMode -> bindMode(owner, label, key, setting)
				is ApiKeybind -> bindKeybind(owner, label, setting)
				is ApiText -> bindText(owner, label, setting)
				is ApiColor -> bindColor(owner, label, setting)
			}
		}
	}

	private fun bindBoolean(owner: SettingOwner, label: AddonText, setting: ApiBoolean) {
		val client = BooleanSetting(label, owner, setting.defaultValue())
		setting.hostBind({ client.isToggled() }, { client.setToggled(it) })
	}

	private fun bindNumber(owner: SettingOwner, label: AddonText, setting: ApiNumber) {
		val client = NumberSetting(label, owner, setting.defaultValue(), setting.min(), setting.max(), setting.isInteger)
		setting.hostBind({ client.getValue() }, { client.setValue(it) })
	}

	private fun bindMode(owner: SettingOwner, label: AddonText, key: String, setting: ApiMode) {
		val options = ArrayList(setting.modes().map { Option(AddonText("$key.$it", it)) })
		val client = ComboSetting(label, owner, AddonText("$key.${setting.defaultValue()}", setting.defaultValue()), options)
		setting.hostBind(
			{ client.getOption().getName() },
			{ client.setOption(client.getOptionByNameKey("$key.$it")) },
		)
	}

	private fun bindKeybind(owner: SettingOwner, label: AddonText, setting: ApiKeybind) {
		val client = KeybindSetting(label, owner, setting.defaultValue())
		setting.hostBind({ client.getKeyCode() }, { client.setKeyCode(it) })
	}

	private fun bindText(owner: SettingOwner, label: AddonText, setting: ApiText) {
		val client = TextSetting(label, owner, setting.defaultValue())
		setting.hostBind({ client.getText() }, { client.setText(it) })
	}

	private fun bindColor(owner: SettingOwner, label: AddonText, setting: ApiColor) {
		val client = ColorSetting(label, owner, Color(setting.defaultValue(), true), true)
		setting.hostBind({ client.getColor().rgb }, { client.setColor(Color(it, true)) })
	}
}
