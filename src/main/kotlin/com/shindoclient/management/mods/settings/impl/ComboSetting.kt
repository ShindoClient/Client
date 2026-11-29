package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.util.ArrayList

class ComboSetting(text: TranslateText?, parent: Mod?, defaultOption: TranslateText, private val options: ArrayList<Option>) : Setting(text, parent) {
    val defaultOption: Option?
    @JvmField var option: Option?

    init {
        this.option = getOptionByNameKey(defaultOption.getKey())
        this.defaultOption = getOptionByNameKey(defaultOption.getKey())

        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.option = defaultOption
    }

    fun getOptions(): ArrayList<Option>? {
        return options
    }

    fun getOptionByNameKey(nameKey: String?): Option? {
        for (op in options) {
            if (op.getNameKey() == nameKey) {
                return op
            }
        }

        return option
    }
}
