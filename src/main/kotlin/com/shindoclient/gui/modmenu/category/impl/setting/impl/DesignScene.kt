package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.ui.comp.impl.CompComboBox
import com.shindoclient.ui.comp.impl.CompToggleButton
import com.shindoclient.ui.comp.impl.CompSlider
import com.shindoclient.management.color.Theme
import com.shindoclient.management.color.palette.ColorType
import java.awt.Color

class DesignScene(parent: SettingCategory?) : SettingScene(parent, TranslateText.APPEARANCE, TranslateText.APPEARANCE_DESCRIPTION, Icons.DESKTOP_20, true) {
    private val themeScroll = Scroll()
    private val accentScroll = Scroll()
    private val sceneScroll = Scroll()
    private var modTheme: CompComboBox? = null
    private var uiBlur: CompToggleButton? = null
    private var blurStrength: CompSlider? = null

    override fun initGui() {
        modTheme = CompComboBox(110f, InternalSettingsMod.Companion.getInstance().getModThemeSetting())
        uiBlur = CompToggleButton(InternalSettingsMod.Companion.getInstance().getBlurSetting())
        blurStrength = CompSlider(0f, 0f, InternalSettingsMod.Companion.getInstance().getBlurStrengthSetting(), 75f)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val currentColor = colorManager.getCurrentColor()

        var offsetX = 0f
        var Index1 = 1
        var Index2 = 1
        val yMov2 = -sceneScroll.getValue()

        val inThemes = MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() + 22 - yMov2).toDouble(), this.getWidth().toDouble(), 50.0)
        val inAccent = MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), (this.getY() + 84 - yMov2).toDouble(), this.getWidth().toDouble(), 50.0)


        if (!inThemes && !inAccent) {
            sceneScroll.onScroll()
        }
        sceneScroll.onAnimation()

        nvg.drawRoundedRect(this.getX().toFloat(), this.getY() - yMov2, this.getWidth()
            .toFloat(), (76 + 61).toFloat(), 6f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawText(TranslateText.THEME.getText(), (this.getX() + 8).toFloat(), this.getY() + 8 - yMov2, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        nvg.save()
        nvg.scissor(this.getX().toFloat(), this.getY() - yMov2, this.getWidth().toFloat(), 72f)
        nvg.translate(themeScroll.getValue(), 0f)


        if (inThemes) {
            themeScroll.onScroll()
        }
        themeScroll.onAnimation()

        for (t in Theme.entries) {
            val alpha = (t.getAnimation().getValue() * 255).toInt()

            nvg.drawRoundedRect(this.getX() + offsetX + 12, this.getY() + 28 - yMov2, 36f, 36f, 6f, t.getNormalBackgroundColor(255))

            t.getAnimation().setAnimation(if (t == colorManager.getTheme()) 1.0f else 0.0f, 16.0)

            nvg.drawGradientOutlineRoundedRect(this.getX() + offsetX + 12, this.getY() + 28 - yMov2, 36f, 36f, 6f, 1.4f * t.getAnimation()
                .getValue(), ColorUtils.applyAlpha(currentColor.getColor1(), alpha), ColorUtils.applyAlpha(currentColor.getColor2(), alpha))

            offsetX += 46f
            Index1++
        }

        themeScroll.setMaxScroll((Index1 - 9.1f) * 46f)

        nvg.restore()

        offsetX = 0f

        nvg.drawText(TranslateText.ACCENT_COLOR.getText(), (this.getX() + 8).toFloat(), this.getY() + 73 - yMov2, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        nvg.save()
        nvg.scissor(this.getX().toFloat(), this.getY() + 91 - yMov2, this.getWidth().toFloat(), 72f)
        nvg.translate(accentScroll.getValue(), 0f)

        if (inAccent) {
            accentScroll.onScroll()
        }
        accentScroll.onAnimation()

        for (c in colorManager.getColors()) {
            nvg.drawGradientRoundedRect(this.getX() + offsetX + 12, this.getY() + 93 - yMov2, 32f, 32f, 6f, c.getColor1(), c.getColor2())

            c.getAnimation().setAnimation(if (c == currentColor) 1.0f else 0.0f, 16.0)

            nvg.drawCenteredText(LegacyIcon.CHECK, this.getX() + offsetX + 12 + (32 / 2f), this.getY() + 108 - yMov2, Color(255, 255, 255, (c.getAnimation()
                .getValue() * 255).toInt()), 16f, Fonts.LEGACYICON)

            offsetX += 40f
            Index2++
        }

        accentScroll.setMaxScroll((Index2 - 10.3f) * 40)

        nvg.restore()

        nvg.drawRoundedRect(this.getX().toFloat(), this.getY() + 65 + 87 - yMov2, this.getWidth()
            .toFloat(), 41f, 6f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawText(TranslateText.HUD_THEME.getText(), (this.getX() + 8).toFloat(), this.getY() + 11.5f + (91 * 2) - yMov2 - 26, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        modTheme!!.setX((this.getX() + this.getWidth() - 120).toFloat())
        modTheme!!.setY(this.getY() + 9.5f + (91 * 2) - yMov2 - 26)
        modTheme!!.draw(mouseX, mouseY, partialTicks)

        nvg.drawRoundedRect(this.getX().toFloat(), this.getY() + 208 - yMov2, this.getWidth().toFloat(), 41f, 6f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawText(TranslateText.UI_BLUR.getText(), (this.getX() + 8).toFloat(), this.getY() + 11.5f + 212 - yMov2, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

        uiBlur!!.setX((this.getX() + this.getWidth() - 44).toFloat())
        uiBlur!!.setY(this.getY() + 9.5f + 210 - yMov2)
        uiBlur!!.draw(mouseX, mouseY, partialTicks)

        if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
            nvg.drawRoundedRect(this.getX().toFloat(), this.getY() + 264 - yMov2, this.getWidth()
                .toFloat(), 41f, 6f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawText(TranslateText.BLUR_STRENGTH.getText(), (this.getX() + 8).toFloat(), this.getY() + 11.5f + 267 - yMov2, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

            blurStrength!!.setX(this.getX() + this.getWidth() - blurStrength!!.getWidth().toFloat() - 10)
            blurStrength!!.setY(this.getY() + 264 + 41 / 2f - blurStrength!!.getHeight().toFloat() / 2f - yMov2)
            blurStrength!!.draw(mouseX, mouseY, partialTicks)
        }

        // 57 is the extra off-panel height
        sceneScroll.setMaxScroll((if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) 57 else 0).toFloat())
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val colorManager = instance.getColorManager()

        val yScrollOff = sceneScroll.getValue()

        var themeOffsetX = themeScroll.getValue()

        for (t in Theme.entries) {
            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + themeOffsetX + 12).toDouble(), (this.getY() + 28 + yScrollOff).toDouble(), 36.0, 36.0) && mouseButton == 0) {
                colorManager.setTheme(t)
            }
            themeOffsetX += 46f
        }

        var accentOffsetX = accentScroll.getValue()

        for (c in colorManager.getColors()) {
            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + accentOffsetX + 12).toDouble(), (this.getY() + 93 + yScrollOff).toDouble(), 32.0, 32.0) && mouseButton == 0) {
                colorManager.setCurrentColor(c)
            }
            accentOffsetX += 40f
        }

        modTheme!!.mouseClicked(mouseX, mouseY, mouseButton)
        uiBlur!!.mouseClicked(mouseX, mouseY, mouseButton)

        if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
            blurStrength!!.mouseClicked(mouseX, mouseY, mouseButton)
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        modTheme!!.mouseReleased(mouseX, mouseY, mouseButton)
        uiBlur!!.mouseReleased(mouseX, mouseY, mouseButton)

        if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
            blurStrength!!.mouseReleased(mouseX, mouseY, mouseButton)
        }
    }
}
