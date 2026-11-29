package com.shindoclient.management.mods

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText

open class SimpleHUDMod(
    icon: String?,
    nameTranslate: TranslateText?,
    descriptionText: TranslateText?,
    alias: String?,
    restricted: Boolean
) : HUDMod(icon, nameTranslate, descriptionText, alias, restricted) {
    fun draw() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val hasIcon = this.icon != null
        val addX = if (hasIcon) this.getTextWidth(this.icon, 9.5f, Fonts.LEGACYICON) + 4 else 0f

        if (this.text != null) {
            val bgWidth = (this.getTextWidth(this.text, 9f, getHudFont(1)) + 10) + addX

            this.drawBackground(bgWidth, 18f)
            this.drawText(this.text, 5.5f + addX, 5.5f, 9f, getHudFont(1))

            if (hasIcon) {
                this.drawText(this.icon, 5.5f, 4f, 10.4f, Fonts.LEGACYICON)
            }

            this.setWidth(bgWidth.toInt())
            this.setHeight(18)
        }
    }

    open val text: String?
        get() = null

    open val icon: String?
        get() = null
}
