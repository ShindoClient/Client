package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import com.shindoclient.ui.comp.Comp
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.ui.comp.impl.CompToggleButton
import com.shindoclient.ui.comp.impl.CompKeybind
import com.shindoclient.management.color.palette.ColorPalette
import com.shindoclient.management.color.palette.ColorType

class GeneralScene(parent: SettingCategory?) : SettingScene(parent, TranslateText.GENERAL, TranslateText.GENERAL_DESCRIPTION, Icons.TEXT_BULLET_LIST_LTR_20, true) {
    private var modMenuKeybind: CompKeybind? = null
    private var clickEffectSetting: CompToggleButton? = null
    private var soundsUISetting: CompToggleButton? = null
    private var mcFontSetting: CompToggleButton? = null

    override fun initGui() {
        modMenuKeybind = CompKeybind(75f, InternalSettingsMod.Companion.getInstance().getModMenuKeybindSetting())
        clickEffectSetting = CompToggleButton(InternalSettingsMod.Companion.getInstance().getClickEffectsSetting())
        soundsUISetting = CompToggleButton(InternalSettingsMod.Companion.getInstance().getSoundsUISetting())
        mcFontSetting = CompToggleButton(InternalSettingsMod.Companion.getInstance().getMCHUDFont())
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        var offsetY = 0
        drawItemInList(TranslateText.OPEN_MOD_MENU.getText(), "Choose which key should open this GUI", this.getY()
            .toFloat(), offsetY.toFloat(), 87f, modMenuKeybind!!, nvg, palette, mouseX, mouseY, partialTicks)
        offsetY += 51
        drawItemInList(TranslateText.CLICK_EFFECT.getText(), TranslateText.CLICK_EFFECT_DESCRIPTION.getText(), this.getY()
            .toFloat(), offsetY.toFloat(), 46f, clickEffectSetting!!, nvg, palette, mouseX, mouseY, partialTicks)
        offsetY += 51
        drawItemInList(TranslateText.UI_SOUNDS.getText(), TranslateText.UI_SOUNDS_DESCRIPTION.getText(), this.getY()
            .toFloat(), offsetY.toFloat(), 46f, soundsUISetting!!, nvg, palette, mouseX, mouseY, partialTicks)
        offsetY += 51
        drawItemInList(TranslateText.MC_FONT.getText(), "If the client should use the minecraft font for the hud", this.getY()
            .toFloat(), offsetY.toFloat(), 46f, mcFontSetting!!, nvg, palette, mouseX, mouseY, partialTicks)
        offsetY += 51
    }

    private fun drawItemInList(
        title: String?,
        description: String?,
        y: Float,
        offset: Float,
        xRemove: Float,
        comp: Comp,
        nvg: NanoVGManager,
        palette: ColorPalette,
        mouseX: Int,
        mouseY: Int,
        partialTicks: Float
    ) {
        nvg.drawRoundedRect(this.getX().toFloat(), y + offset, this.getWidth().toFloat(), 41f, 6f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawText(title, (this.getX() + 8).toFloat(), y + 9.5f + offset, palette.getFontColor(ColorType.DARK), 12.5f, Fonts.MEDIUM)
        nvg.drawText(description, (this.getX() + 8).toFloat(), y + 23.5f + offset, palette.getFontColor(ColorType.NORMAL), 7.5f, Fonts.REGULAR)
        comp.setX(this.getX() + this.getWidth() - xRemove)
        comp.setY(y + 12.5f + offset)
        comp.draw(mouseX, mouseY, partialTicks)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo? = Shindo.Companion.getInstance()
        modMenuKeybind!!.mouseClicked(mouseX, mouseY, mouseButton)
        clickEffectSetting!!.mouseClicked(mouseX, mouseY, mouseButton)
        soundsUISetting!!.mouseClicked(mouseX, mouseY, mouseButton)
        mcFontSetting!!.mouseClicked(mouseX, mouseY, mouseButton)
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (modMenuKeybind!!.isBinding()) {
            modMenuKeybind!!.keyTyped(typedChar, keyCode)
        }
    }
}
