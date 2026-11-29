package com.shindoclient.gui.mainmenu.impl.welcome

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import eu.shoroa.contrib.render.Blur
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.utils.render.BlurUtils
import com.shindoclient.utils.buffer.ScreenAlpha
import com.shindoclient.animation.normal.Direction
import com.shindoclient.management.language.Language
import com.shindoclient.management.language.LanguageManager
import java.awt.Color

class LanguageSelectScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0

    private var fadeAnimation: Animation? = null
    private val screenAlpha = ScreenAlpha()
    private val scroll = Scroll()
    var languageManager: LanguageManager = Shindo.Companion.getInstance().getLanguageManager()
    private var currentLanguage: Language = languageManager.getCurrentLanguage()

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)

        width = 280
        height = 146
        x = sr.getScaledWidth() / 2 - (width / 2)
        y = sr.getScaledHeight() / 2 - (height / 2)

        if (fadeAnimation == null) {
            fadeAnimation = DecelerateAnimation(800, 1.0)
            fadeAnimation!!.setDirection(Direction.FORWARDS)
            fadeAnimation!!.reset()
        }

        BlurUtils.drawBlurScreen(14f)

        screenAlpha.wrap(Runnable { drawNanoVG() }, fadeAnimation!!.getValueFloat())

        if (fadeAnimation!!.isDone(Direction.BACKWARDS)) {
            this.setCurrentScene(this.getSceneByClass(ThemeSelectScene::class.java))
        }
    }

    private fun drawNanoVG() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val currentColor = instance.getColorManager().getCurrentColor()

        var offsetX = 0
        var index = 1

        Blur.drawBlurMod(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 8f)
        nvg.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 8f, this.getBackgroundColor())
        nvg.drawCenteredText("Choose a Language", (x + (width / 2)).toFloat(), (y + 14).toFloat(), Color.WHITE, 16f, Fonts.MEDIUM)
        nvg.drawRect(x.toFloat(), (y + 27).toFloat(), width.toFloat(), 1f, Color.WHITE)

        scroll.onScroll()
        scroll.onAnimation()

        nvg.save()
        nvg.scissor(x.toFloat(), (y + 27).toFloat(), width.toFloat(), (height - 27).toFloat())
        nvg.translate(scroll.getValue(), 0f)

        for (lang in Language.entries) {
            nvg.drawRoundedImage(lang.getFlag(), (x + offsetX + 14).toFloat(), (y + 42).toFloat(), 90f, 56f, 4f)
            nvg.drawCenteredText(lang.getName(), (x + offsetX + 14 + (90 / 2)).toFloat(), (y + 111).toFloat(), Color.WHITE, 7f, Fonts.REGULAR)
            if (lang == currentLanguage) {
                nvg.drawGradientOutlineRoundedRect((x + offsetX + 14).toFloat(), (y + 42).toFloat(), 90f, 56f, 6f, 2f, currentColor.getColor1(), currentColor.getColor2())
            }
            offsetX += 102
            index++
        }

        scroll.setMaxScroll((index - 3.58f) * 102)

        nvg.restore()

        nvg.drawRoundedRect((x + width - 86).toFloat(), (y + height - 26).toFloat(), 80f, 20f, 6f, this.getBackgroundColor())
        nvg.drawCenteredText("Next", (x + width - 86 + (80 / 2)).toFloat(), (y + height - 15).toFloat(), Color.WHITE, 10f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        var offsetX = scroll.getValue()

        for (lang in Language.entries) {
            if (MouseUtils.isInside(mouseX, mouseY, (x + offsetX + 14).toDouble(), (y + 42).toDouble(), 90.0, 56.0) && mouseButton == 0) {
                currentLanguage = lang
            }

            offsetX += 102f
        }

        if (MouseUtils.isInside(mouseX, mouseY, (x + width - 86).toDouble(), (y + height - 26).toDouble(), 80.0, 20.0) && mouseButton == 0) {
            Shindo.Companion.getInstance().getLanguageManager().setCurrentLanguage(currentLanguage)
            fadeAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }
}
