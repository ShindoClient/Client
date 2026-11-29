package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.ShindoMeta
import com.shindoclient.management.color.palette.ColorType

class AboutScene(parent: SettingCategory?) : SettingScene(parent, TranslateText.ABOUT, TranslateText.ABOUT_DESCRIPTION, Icons.INFO_20, true) {
    override fun initGui() {
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        var yOff = 0f
        nvg.drawCenteredTextWithShadow(Icons.GLIDE, (getX() + getWidth() / 2).toFloat(), (getY() + 30).toFloat(), palette.getFontColor(ColorType.DARK)
            .getRGB(), 5f, 30f, Fonts.ICON_OUTLINE)
        yOff += nvg.getTextHeight(Icons.GLIDE, 30f, Fonts.ICON_OUTLINE)
        nvg.drawCenteredTextWithShadow(ShindoMeta.CLIENT_NAME + "Client", (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.DARK)
            .getRGB(), 5f, 14f, Fonts.MEDIUM)
        yOff += nvg.getTextHeight(ShindoMeta.CLIENT_NAME + "Client", 14f, Fonts.MEDIUM)
        nvg.drawCenteredTextWithShadow(String.format("%s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER), (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.NORMAL)
            .getRGB(), 5f, 8f, Fonts.REGULAR)
    }


    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo? = Shindo.Companion.getInstance()
    }
}
