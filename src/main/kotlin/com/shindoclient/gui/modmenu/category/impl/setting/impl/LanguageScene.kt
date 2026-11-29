package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.Language

class LanguageScene(parent: SettingCategory?) : SettingScene(parent, TranslateText.LANGUAGE, TranslateText.LANGUAGE_DESCRIPTION, Icons.GLOBE_20, true) {
    private val languageScroll = Scroll()

    override fun initGui() {
        languageScroll.resetAll()
    }


    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val palette = instance.getColorManager().getPalette()
        val currentColor = instance.getColorManager().getCurrentColor()
        val languageManager = instance.getLanguageManager()

        var offsetY = 0f

        nvg.scissor(this.getX().toFloat(), (this.getY() - 15).toFloat(), this.getWidth().toFloat(), (this.getHeight() + 45).toFloat())
        nvg.translate(0f, languageScroll.getValue())

        for (lang in Language.entries) {
            nvg.drawRoundedRect(this.getX().toFloat(), this.getY() + offsetY, this.getWidth().toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawRoundedImage(lang.getFlag(), (this.getX() + 6).toFloat(), this.getY() + offsetY + 6, (3 * 14).toFloat(), (2 * 14).toFloat(), 4f)
            nvg.drawText(lang.getName(), (this.getX() + 56).toFloat(), this.getY() + offsetY + 15f, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

            lang.getAnimation().setAnimation(if (lang == languageManager.getCurrentLanguage()) 1.0f else 0.0f, 16.0)

            nvg.drawText(LegacyIcon.CHECK, (this.getX() + this.getWidth() - 28).toFloat(), this.getY() + 12 + offsetY, ColorUtils.applyAlpha(palette.getFontColor(ColorType.DARK)
                .getRGB(), (lang.getAnimation().getValue() * 255).toInt()), 16f, Fonts.LEGACYICON)

            offsetY += 50f
        }

        languageScroll.onScroll()
        languageScroll.onAnimation()
        languageScroll.setMaxScroll((Language.entries.size - 5.25f) * 50)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val languageManager = instance.getLanguageManager()

        var offsetY = 0 + languageScroll.getValue()
        if (!MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() - 15).toDouble(), this.getWidth()
                .toDouble(), (this.getHeight() + 45).toDouble())
        ) {
            return
        }
        for (lang in Language.entries) {
            if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() + offsetY).toDouble(), this.getWidth()
                    .toDouble(), 40.0) && mouseButton == 0
            ) {
                languageManager.setCurrentLanguage(lang)
            }

            offsetY += 50f
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        languageScroll.onKey(keyCode)
    }
}
