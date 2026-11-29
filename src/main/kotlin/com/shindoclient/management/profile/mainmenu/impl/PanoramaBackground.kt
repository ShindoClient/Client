package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.management.language.TranslateText
import net.minecraft.util.ResourceLocation

class PanoramaBackground(id: Int, val nameTranslate: TranslateText, val image: ResourceLocation?) : Background(id, nameTranslate.getText()) {
    override fun getName(): String? {
        return nameTranslate.getText()
    }

    val nameKey: String?
        get() = nameTranslate.getKey()
}