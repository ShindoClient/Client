package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.combo.Option


class ComboSetting : Setting {
    private val options: ArrayList<Option>

    private var defaultOption: Option
    private var option: Option

    constructor(text: TranslateText, parent: Mod, defaultOption: TranslateText, options: ArrayList<Option>) : super(text, parent){


        this.options = options
        this.option = getOptionByNameKey(defaultOption.getKey())
        this.defaultOption = getOptionByNameKey(defaultOption.getKey())

        Shindo.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.option = defaultOption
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
    fun setOption (option: Option) {
        this.option = option
    }

    fun getDefaultOption() = defaultOption
}
