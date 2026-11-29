package com.shindoclient.gui.gamemenus.elements

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import eu.shoroa.contrib.render.Blur
import com.shindoclient.gui.widget.WidgetButtonBase
import com.shindoclient.types.Color
import net.minecraft.util.ResourceLocation
import java.io.File

class ElementCard : WidgetButtonBase {
    private val title: TranslateText
    private val titleS: String?
    private val description: TranslateText
    private val img: ResourceLocation?
    private val imgFile: File?

    private val COLOR = Color(0x00E0E0E0)

    private var selectable = false
    private var selected = false

    constructor(title: TranslateText, x: Float, y: Float, width: Float, height: Float, onClick: Runnable?) : super(x, y, width, height, onClick) {
        this.titleS = ""
        this.title = title
        this.description = TranslateText.EMPTY_STRING
        this.img = null
        this.imgFile = null
    }

    constructor(
        title: TranslateText,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        selectable: Boolean,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = ""
        this.title = title
        this.description = TranslateText.EMPTY_STRING
        this.selectable = selectable
        this.img = null
        this.imgFile = null
    }

    constructor(
        title: TranslateText,
        description: TranslateText,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = ""
        this.title = title
        this.description = description
        this.img = null
        this.imgFile = null
    }

    constructor(
        title: TranslateText,
        description: TranslateText,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        selectable: Boolean,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = ""
        this.title = title
        this.description = description
        this.selectable = selectable
        this.img = null
        this.imgFile = null
    }

    constructor(
        title: TranslateText,
        description: TranslateText,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        selectable: Boolean,
        img: ResourceLocation?,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = ""
        this.title = title
        this.description = description
        this.selectable = selectable
        this.img = img
        this.imgFile = null
    }

    constructor(
        titleS: String?,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        selectable: Boolean,
        selected: Boolean,
        img: ResourceLocation?,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = titleS
        this.title = TranslateText.EMPTY_STRING
        this.description = TranslateText.EMPTY_STRING
        this.selectable = selectable
        this.img = img
        this.imgFile = null
        this.selected = selected
    }

    constructor(
        titleS: String?,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        selectable: Boolean,
        selected: Boolean,
        img: File?,
        onClick: Runnable?
    ) : super(x, y, width, height, onClick) {
        this.titleS = titleS
        this.title = TranslateText.EMPTY_STRING
        this.description = TranslateText.EMPTY_STRING
        this.selectable = selectable
        this.img = null
        this.imgFile = img
        this.selected = selected
    }


    override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
        super.render(renderer, mouseX, mouseY)

        if (isHovered) hoverAnimation.forceFinish()

        COLOR.setAlpha(0.3f + hoverAnimation.getLinearValue() * 0.2f)

        if (img != null) {
            renderer.drawRoundedImage(img, getX(), getY(), getWidth(), getHeight(), 4.5f)
        } else if (imgFile != null) {
            renderer.drawRoundedImage(imgFile, getX(), getY(), getWidth(), getHeight(), 4.5f)
        } else {
            Blur.drawBlurMod(getBounds(), 4.5f)
            renderer.drawRoundedRect(getBounds(), 4.5f, COLOR.toARGB())
        }
        if (description != TranslateText.EMPTY_STRING) {
            renderer.drawText(title.getText(), getX() + 5, getY() + getHeight() - 5 - renderer.getTextHeight(description.getText(), 10f, Fonts.SEMIBOLD) - renderer.getTextHeight(title.getText(), 10f, Fonts.SEMIBOLD), -1, 10f, Fonts.SEMIBOLD)
            renderer.drawText(description.getText(), getX() + 5, getY() + getHeight() - 5 - renderer.getTextHeight(description.getText(), 7f, Fonts.REGULAR), -1, 7f, Fonts.REGULAR)
        } else {
            if (title != TranslateText.EMPTY_STRING) {
                renderer.drawText(title.getText(), getX() + 5, getY() + getHeight() - 5 - renderer.getTextHeight(title.getText(), 9.5f, Fonts.SEMIBOLD), -1, 9.5f, Fonts.SEMIBOLD)
            } else {
                renderer.drawText(titleS, getX() + 5, getY() + getHeight() - 5 - renderer.getTextHeight(title.getText(), 9.5f, Fonts.SEMIBOLD), -1, 9.5f, Fonts.SEMIBOLD)
            }
        }
        if (this.selected) {
            renderer.drawOutlineRoundedRect(getBounds().x, getBounds().y, getBounds().width, getBounds().height, 4.5f, 2f, -0x101011)
        }
    }

    override fun mouseReleased(mouseX: Float, mouseY: Float, button: Int): Boolean {
        this.selected = this.isHovered && button == 0
        return super.mouseReleased(mouseX, mouseY, button)
    }

    fun setSelected(state: Boolean) {
        this.selected = state
    }
}
