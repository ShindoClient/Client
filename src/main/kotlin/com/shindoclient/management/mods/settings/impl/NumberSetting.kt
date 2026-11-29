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
    val defaultValue: Double
    val minValue: Double
    val maxValue: Double
    private val integer: Boolean

    init {
        this.defaultValue = value
        this.minValue = minValue
        this.maxValue = maxValue
        this.integer = integer

        Shindo.Companion.getInstance().getModManager().addSettings(this)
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

    val valueInt: Int
        get() {
            if (integer) {
                this.value = value.toInt().toDouble()
            }

            return value.toInt()
        }

    val valueFloat: Float
        get() {
            if (integer) {
                this.value = value.toInt().toDouble()
            }

            return value.toFloat()
        }

    val valueLong: Long
        get() {
            if (integer) {
                this.value = value.toInt().toDouble()
            }

            return value.toLong()
        }

    fun setValue(value: Double) {
        this.value = value
    }
}
