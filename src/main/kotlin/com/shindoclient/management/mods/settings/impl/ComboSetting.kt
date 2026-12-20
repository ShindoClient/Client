package com.shindoclient.management.mods.settings.impl

import com.shindoclient.management.language.Translatable
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.mods.settings.impl.combo.Option


class ComboSetting: Setting {
	private val options: ArrayList<Option>
	private val dropdown: Boolean
	private val saved: Boolean
	private var onChange: ((Option) -> Unit)? = null

	private var defaultOption: Option
	private var option: Option

	constructor(text: Translatable, parent: SettingOwner, defaultOption: Translatable, options: ArrayList<Option>, dropdown: Boolean = false, saved: Boolean = true): super(text, parent) {

		this.options = options
		this.dropdown = dropdown
		this.saved = saved
		this.option = getOptionByNameKey(defaultOption.getKey())
		this.defaultOption = getOptionByNameKey(defaultOption.getKey())

		parent.registerSetting(this)
	}

	override fun reset() {
		setOption(defaultOption)
	}

	override fun isSaved(): Boolean {
		return saved
	}

	fun getOptions(): ArrayList<Option> {
		return options
	}

	fun getOptionByNameKey(nameKey: String?): Option {
		for (op in options) {
			if (op.getNameKey() == nameKey) {
				return op
			}
		}

		return option
	}

	fun getOption() = option
	fun setOption(option: Option) {
		if (this.option == option) {
			return
		}
		this.option = option
		onChange?.invoke(option)
	}

	fun setOnChange(onChange: ((Option) -> Unit)?) {
		this.onChange = onChange
	}

	fun getDefaultOption() = defaultOption

	fun isDropdown() = dropdown
}
