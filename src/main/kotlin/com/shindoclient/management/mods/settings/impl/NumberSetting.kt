package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting


class NumberSetting: Setting {
	private var defaultValue: Double
	private var value: Double
	private var minValue: Double
	private var maxValue: Double
	private var integer: Boolean

	constructor(text: TranslateText, parent: Mod, defaultValue: Double, minValue: Double, maxValue: Double, integer: Boolean): super(text, parent) {
		this.value = defaultValue
		this.defaultValue = defaultValue
		this.minValue = minValue
		this.maxValue = maxValue
		this.integer = integer

		getInstance().getModManager().addSettings(this)
	}

	 override fun reset() {
		this.value = defaultValue
	}

	fun getValue(): Double {
		if (integer) {
			this.value = value.toInt().toDouble()
		}

		return value
	}

	fun getValueInt(): Int {
		if (integer) {
			this.value = value.toInt().toDouble()
		}

		return value.toInt()
	}

	fun getValueFloat(): Float {
		if (integer) {
			this.value = value.toInt().toDouble()
		}

		return value.toFloat()
	}

	fun getValueLong(): Long {
		if (integer) {
			this.value = value.toInt().toDouble()
		}

		return value.toLong()
	}

	fun setValue(value: Double) {
		this.value = value
	}

	fun getMinValue(): Double {
		return minValue
	}

	fun getMaxValue(): Double {
		return maxValue
	}

	fun getDefaultValue(): Double {
		return defaultValue
	}
}
