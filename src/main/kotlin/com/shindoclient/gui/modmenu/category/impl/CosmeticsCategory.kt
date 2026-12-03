package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.cape.CapeCategory
import com.shindoclient.management.cape.impl.Cape
import com.shindoclient.management.cape.impl.CustomCape
import com.shindoclient.management.cape.impl.NormalCape
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.SearchUtils
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.awt.Color


class CosmeticsCategory(parent: GuiModMenu) : Category(parent, TranslateText.COSMETICS, Lucide.SHOPPING_CART, true, true) {

    private lateinit var currentCategory: CapeCategory
    @JvmField var noColour: Color = Color(0, 0, 0, 0)


     override fun initGui() {
        currentCategory = CapeCategory.ALL
    }

     override fun initCategory() {
        scroll.resetAll()
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()
        val palette = colorManager.getPalette()
        val capeManager = instance.getCapeManager()
        val defaultColor = palette.getBackgroundColor(ColorType.DARK)

        var offsetX = 0
        var capeCount = 0
        var offsetY = 13f
        var index = 1
        var prevIndex = 1

        nvg.save()
        nvg.translate(0f, scroll.getValue())

        for (c in CapeCategory.entries) {
            val textWidth = nvg.getTextWidth(c.name!!, 9f, Fonts.MEDIUM)
            val isCurrentCategory = c == currentCategory

            c.backgroundAnimation.setAnimation(if (isCurrentCategory) 1.0f else 0.0f, 16.0)

            val color1 = applyAlpha(accentColor.getColor1(), (c.backgroundAnimation.value * 255).toInt())
            val color2 = applyAlpha(accentColor.getColor2(), (c.backgroundAnimation.value * 255).toInt())
            val textColor = c.textColorAnimation.getColor(if (isCurrentCategory) Color.WHITE else palette.getFontColor(ColorType.DARK), 20)

            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, defaultColor)
            nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY - 3, textWidth + 20, 16f, 6f, color1, color2)

            nvg.drawText(c.name, this.getX() + 15 + offsetX + ((textWidth + 20) - textWidth) / 2, this.getY() + offsetY + 1.5f, textColor, 9f, Fonts.MEDIUM)

            offsetX += (textWidth + 28).toInt()
        }

        offsetX = 0
        offsetY += 23
        capeCount = 0

        for (cape in capeManager.capes) {
            if (filterCape(cape)) {
                continue
            }

            cape.animation.setAnimation(if (cape == capeManager.getCurrentCape()) 1.0f else 0.0f, 16.0)
            nvg.drawGradientRoundedRect((this.getX() + 15 + offsetX - 2).toFloat(), this.getY() + offsetY - 2, (88 + 4).toFloat(), (135 + 4).toFloat(), 8.5f, applyAlpha(accentColor.getColor1(), (cape.animation.value * 255).toInt()), applyAlpha(accentColor.getColor2(), (cape.animation.value * 255).toInt()))
            nvg.drawRoundedRect((this.getX() + 15 + offsetX).toFloat(), this.getY() + offsetY, 88f, 135f, 8f, palette.getBackgroundColor(ColorType.DARK))

            when(cape) {
                is NormalCape -> {
                    if (cape.sample != null) {
                        nvg.drawRoundedImage(cape.sample, (this.getX() + 24 + offsetX).toFloat(), this.getY() + offsetY + 9, 70f, 105f, 8f)
                    }
                }
                is CustomCape -> {
                    if (cape.sample != null) {
                        nvg.drawRoundedImage(cape.sample, (this.getX() + 24 + offsetX).toFloat(), this.getY() + offsetY + 9, 70f, 105f, 8f)
                    }
                }
            }

            val cColour = palette.getFontColor(ColorType.DARK)
            nvg.drawCenteredText(cape.name!!, (this.getX() + 15 + offsetX + (88 / 2)).toFloat(), this.getY() + offsetY + 120.5f + 5, cColour, 10f, Fonts.MEDIUM)

            offsetX += 100

            if (index % 4 == 0) {
                offsetX = 0
                offsetY += 147f
                prevIndex++
            }

            index++
            capeCount++
        }

        scroll.setMaxScroll(if (prevIndex == 1) 0f else offsetY - (147 / 1.48f))

        nvg.restore()
        if (currentCategory == CapeCategory.CUSTOM) {
            if (capeCount == 0) {
                nvg.drawCenteredText("You have no custom capes.", (getX() + (getWidth() / 2)).toFloat(), (getY() + (getHeight() / 2) - 14 + 6).toFloat(), palette.getFontColor(ColorType.DARK), 12f, Fonts.SEMIBOLD)
                nvg.drawCenteredText("You can click the folder button at the top to open the folder!", (getX() + (getWidth() / 2)).toFloat(), getY() + (getHeight() / 2) + 4.5f, palette.getFontColor(ColorType.DARK), 9f, Fonts.MEDIUM)
                nvg.drawCenteredText("(Glide only supports capes that are PNG using Minecraft layout. You may need to restart Glide!)", (getX() + (getWidth() / 2)).toFloat(), getY() + (getHeight() / 2) + 12 + 3.5f, palette.getFontColor(ColorType.NORMAL), 7f, Fonts.REGULAR)
            }
            // you may need to reload the game
        }

        nvg.drawVerticalGradientRect((getX() + 15).toFloat(), this.getY()
            .toFloat(), (getWidth() - 30).toFloat(), 12f, palette.getBackgroundColor(ColorType.NORMAL), noColour) //top
        nvg.drawVerticalGradientRect((getX() + 15).toFloat(), (this.getY() + this.getHeight() - 12).toFloat(), (getWidth() - 30).toFloat(), 12f, noColour, palette.getBackgroundColor(ColorType.NORMAL)) // bottom
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (!isInside(mouseX, mouseY, getX().toDouble(), getY().toDouble(), getWidth().toDouble(), getHeight().toDouble())) return

        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        var offsetX = 0
        var offsetY = 13 + scroll.getValue()
        val capeManager = instance.getCapeManager()
        var index = 1

        for (c in CapeCategory.entries) {
            val textWidth = nvg.getTextWidth(c.name!!, 9f, Fonts.MEDIUM)

            if (isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY - 3).toDouble(), (textWidth + 20).toDouble(), 16.0) && mouseButton == 0) {
                currentCategory = c
            }

            offsetX = (offsetX + (textWidth + 28)).toInt()
        }

        offsetX = 0
        offsetY += 23

        for (cape in capeManager.capes) {
            if (filterCape(cape)) {
                continue
            }

            if (isInside(mouseX, mouseY, (this.getX() + 15 + offsetX).toDouble(), (this.getY() + offsetY).toDouble(), 88.0, 135.0) && mouseButton == 0) {
                capeManager.setCurrentCape(cape)
            }

            offsetX += 100

            if (index % 4 == 0) {
                offsetX = 0
                offsetY += 147f
            }

            index++
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        scroll.onKey(keyCode)
        if (keyCode != 0xD0 && keyCode != 0xC8 && keyCode != Keyboard.KEY_ESCAPE) this.getSearchBox().setFocused(true)
    }

    private fun filterCape(cape: Cape): Boolean {
        if (currentCategory != CapeCategory.ALL && currentCategory != cape.category) {
            return true
        }

        if (this.getSearchBox().getText().isNotEmpty() && !SearchUtils.isSimillar(cape.name!!, this.getSearchBox().getText())) {
            return true
        }

        return false
    }
}
