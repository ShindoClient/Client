package com.shindoclient.gui.gamemenus.elements

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import eu.shoroa.contrib.render.Blur
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.profile.mainmenu.BackgroundManager
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.gui.widget.WidgetButtonBase
import com.shindoclient.management.profile.mainmenu.impl.Background
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.types.Color
import net.minecraft.util.ResourceLocation
import java.io.File
import java.lang.Exception
import java.lang.IllegalStateException

class ElementBackgroundCard(
    val bg: Background?,
    private val bm: BackgroundManager,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    mainAction: Runnable?,
    icon: String?,
    doSomething: Runnable?
) : WidgetButtonBase(x, y, width, height, mainAction) {
    private val title: String?
    private val imgFile: File?
    private val img: ResourceLocation?
    var imgIcon: String? = Icons.DOCUMENT_QUESTION_MARK_20
    var doSomething: Runnable? = null
    var doSomethingIcon: String? = null

    private val COLOR = Color(0x00E0E0E0)

    constructor(
        bg: Background?,
        bm: BackgroundManager,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        onClick: Runnable?
    ) : this(bg, bm, x, y, width, height, onClick, null, null)

    constructor(
        bg: Background?,
        bm: BackgroundManager,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        imgIcon: String?,
        onClick: Runnable?
    ) : this(bg, bm, x, y, width, height, onClick, null, null) {
        this.imgIcon = imgIcon
    }


    init {
        this.doSomething = doSomething
        this.doSomethingIcon = icon

        if (bg is CustomBackground) {
            this.title = bg.getName()
            this.imgFile = bg.getImage()
            this.img = null
        } else {
            this.imgFile = null
            if (bg is DefaultBackground) {
                this.title = bg.getName()
                if (bg.getId() == 999) {
                    img = null // fake add button
                } else {
                    img = bg.getImage()
                }
            } else if (bg is PanoramaBackground) {
                this.title = bg.getName()
                img = bg.getImage()
            } else {
                throw IllegalStateException("WHAT THE FUCK ADD THE IMAGE INTO THE BG SELECTOR U ABSOLUTE UPSIDE DOWN BUCKET, IF YOU AS A USER SEE THIS CALL BREADCAT AN IDIOT")
            }
        }
    }


    override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
        super.render(renderer, mouseX, mouseY)

        if (isHovered) hoverAnimation.forceFinish()

        COLOR.setAlpha(0.3f + hoverAnimation.getLinearValue() * 0.2f)

        renderer.drawShadow(getX(), getY(), getWidth(), getHeight(), 4.5f)
        if (img != null) {
            renderer.drawRoundedImage(img, getX(), getY(), getWidth(), getHeight(), 4.5f)
        } else if (imgFile != null) {
            renderer.drawRoundedImage(imgFile, getX(), getY(), getWidth(), getHeight(), 4.5f)
        } else {
            Blur.drawBlurMod(getBounds(), 4.5f)
            renderer.drawRoundedRect(getBounds(), 4.5f, COLOR.toARGB())
            renderer.drawTextWithShadow(imgIcon, getX() + 5, getY() + 5, -0x1, 5f, 20f, Fonts.ICON_OUTLINE)
        }

        renderer.drawTextWithShadow(renderer.getLimitText(title, 10f, Fonts.SEMIBOLD, getWidth() - 20), getX() + 5, getY() + getHeight() - 5 - renderer.getTextHeight(title, 10f, Fonts.SEMIBOLD), -1, 5f, 10f, Fonts.SEMIBOLD)

        if (doSomethingIcon != null) {
            renderer.drawRoundedRect(getX() + getWidth() - 25, getY() + 5, 20f, 20f, 2.4f, 0x45FFFFFF)
            renderer.drawCenteredTextWithShadow(doSomethingIcon, getX() + getWidth() - 15, getY() + 15, -0x1, 5f, 10f, Fonts.ICON_OUTLINE)
        }

        if (bm.getCurrentBackground() == bg) {
            renderer.drawOutlineRoundedRect(getBounds().x, getBounds().y, getBounds().width, getBounds().height, 4.5f, 2f, -0x101011)
        }
    }

    override fun mouseReleased(mouseX: Float, mouseY: Float, button: Int): Boolean {
        if (MouseUtils.isInside(mouseX.toInt(), mouseY.toInt(), (getX() + getWidth() - 25).toDouble(), (getY() + 5).toDouble(), 20.0, 20.0)) {
            try {
                if (doSomething != null && doSomethingIcon != null) doSomething!!.run()
                wasClicked = false
                return true
            } catch (whatFuck: Exception) {
                ShindoLogger.error("You found an unintentional feature...", whatFuck)
            }
        }
        return super.mouseReleased(mouseX, mouseY, button)
    }
}
