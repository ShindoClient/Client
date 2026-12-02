package com.shindoclient.gui.gamemenus.elements

import com.shindoclient.gui.widget.WidgetButtonBase
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.types.Color
import eu.shoroa.contrib.render.Blur
import org.lwjgl.nanovg.NanoVG


class ElementButton : WidgetButtonBase {
    private var text: TranslateText

    private val COLOR = Color(0x78E0E0E0)

    constructor(text: TranslateText, x: Float, y: Float, width: Float, height: Float, onClick: Runnable) : super(x, y, width, height, onClick) {

        this.text = text
    }

    override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
        super.render(renderer, mouseX, mouseY)

        if (isHovered) hoverAnimation.forceFinish()

        COLOR.setAlpha(0.3f + hoverAnimation.linearValue * 0.2f)

        Blur.drawBlurMod(getBounds(), 4.5f)
        renderer.drawRoundedRect(getBounds(), 4.5f, COLOR.toARGB())
        renderer.drawBlurredText(text.getText(), getX() + getWidth() / 2f, getY() + getHeight() / 2f, -0x1000000, 12f, 9.5f, NanoVG.NVG_ALIGN_CENTER or NanoVG.NVG_ALIGN_MIDDLE, Fonts.SEMIBOLD)
        renderer.drawCenteredText(text.getText(), getX() + getWidth() / 2f, getY() + getHeight() / 2f, -1, 9.5f, Fonts.SEMIBOLD)
    }
}
