package com.shindoclient.gui.mainmenu.widget

import com.shindoclient.gui.widget.WidgetButtonBase
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.types.Color
import com.shindoclient.utils.MathUtils.interpolateARGB
import eu.shoroa.contrib.render.Blur
import org.lwjgl.nanovg.NanoVG


class WidgetMenuIconButton : WidgetButtonBase {
    private val iconFont: Font
    private val icon: String
    private val hoverColor: Color

    private val COLOR = Color(0x78E0E0E0)
    private val TEXT_BASE = Color(-1)
    private val TEXT = Color(-1)

    constructor(iconFont: Font, icon: String, hoverColor: Color, x: Float, y: Float, width: Float, height: Float, onClick: Runnable) : super(x, y, width, height, onClick) {
        this.iconFont = iconFont
        this.icon = icon
        this.hoverColor = hoverColor
    }

     override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
        super.render(renderer, mouseX, mouseY)

        if (isHovered) hoverAnimation.forceFinish()

        Color.Interpolate(TEXT_BASE, hoverColor, hoverAnimation.linearValue, TEXT)
        COLOR.setAlpha(0.3f + hoverAnimation.linearValue * 0.2f)

        Blur.drawBlurMod(getBounds(), 4.5f)
        renderer.drawRoundedRect(getBounds(), 4.5f, COLOR.toARGB())
        renderer.drawBlurredText(icon, getX() + getWidth() / 2f, getY() + getHeight() / 2f, interpolateARGB(-0x4e000000, hoverColor.toARGB(), hoverAnimation.linearValue), 12f, 16f, NanoVG.NVG_ALIGN_CENTER or NanoVG.NVG_ALIGN_MIDDLE, iconFont)
        renderer.drawCenteredText(icon, getX() + getWidth() / 2f, getY() + getHeight() / 2f, TEXT.toARGB(), 16f, iconFont)
    }
}
