package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.management.language.TranslateText
import net.minecraft.util.ResourceLocation


class PanoramaBackground : Background {

    private val nameTranslate: TranslateText
    private val image: ResourceLocation

    constructor(id: Int, nameTranslate: TranslateText, image: ResourceLocation) : super(id, nameTranslate.getText()) {
        this.nameTranslate = nameTranslate
        this.image = image
    }

    override fun getName(): String {
        return nameTranslate.getText()
    }

    fun getNameKey(): String {
        return nameTranslate.getKey()
    }

    fun getNameTranslate(): TranslateText {
        return nameTranslate
    }

    fun getImage(): ResourceLocation {
        return image
    }
}