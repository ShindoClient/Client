package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting

class NumberSetting(
    text: TranslateText?,
    parent: Mod?,
    private var value: Double,
    minValue: Double,
    maxValue: Double,
    integer: Boolean
) : Setting(text, parent) {
    private val defaultValue: Double
    private val minValue: Double
    private val maxValue: Double
    private val integer: Boolean

    init {
        this.defaultValue = value
        this.minValue = minValue
        this.maxValue = maxValue
        this.integer = integer

        Shindo.getInstance().getModManager().addSettings(this)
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

    fun getMinValue() = minValue
    fun getMaxValue() = maxValue
    fun getDefaultValue() = defaultValue
}
