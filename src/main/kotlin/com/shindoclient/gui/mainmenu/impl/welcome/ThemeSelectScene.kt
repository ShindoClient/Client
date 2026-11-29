package com.shindoclient.gui.mainmenu.impl.welcome

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import eu.shoroa.contrib.render.Blur
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.management.color.Theme
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.utils.render.BlurUtils
import com.shindoclient.utils.buffer.ScreenAlpha
import com.shindoclient.animation.normal.Direction
import java.awt.Color

class ThemeSelectScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0

    private var fadeAnimation: Animation? = null
    private val screenAlpha = ScreenAlpha()
    private val scroll = Scroll()
    private var currentTheme = Theme.DARK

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
            this.setCurrentScene(this.getSceneByClass(AccentColorSelectScene::class.java))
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
        nvg.drawCenteredText("Choose a theme", (x + (width / 2)).toFloat(), (y + 14).toFloat(), Color.WHITE, 16f, Fonts.MEDIUM)
        nvg.drawRect(x.toFloat(), (y + 27).toFloat(), width.toFloat(), 1f, Color.WHITE)

        scroll.onScroll()
        scroll.onAnimation()

        nvg.save()
        nvg.scissor(x.toFloat(), (y + 27).toFloat(), width.toFloat(), (height - 27).toFloat())
        nvg.translate(scroll.getValue(), 0f)

        for (t in Theme.entries) {
            t.getAnimation().setAnimation(if (currentTheme == t) 1.0f else 0.0f, 16.0)

            drawModMenuExample((x + offsetX + 14).toFloat(), (y + 42).toFloat(), t)
            nvg.save()
            nvg.setAlpha(t.getAnimation().getValue())
            nvg.drawGradientOutlineRoundedRect((x + offsetX + 14).toFloat(), (y + 42).toFloat(), 90f, 56f, 6f, 1f, currentColor.getColor1(), currentColor.getColor2())
            nvg.restore()
            nvg.drawCenteredText(t.getName(), (x + offsetX + 14 + (90 / 2)).toFloat(), (y + 109).toFloat(), Color.WHITE, 9.5f, Fonts.REGULAR)

            offsetX += 102
            index++
        }

        scroll.setMaxScroll((index - 3.58f) * 102)

        nvg.restore()

        nvg.drawRoundedRect((x + width - 86).toFloat(), (y + height - 26).toFloat(), 80f, 20f, 6f, this.getBackgroundColor())
        nvg.drawCenteredText("Next", (x + width - 86 + (80 / 2)).toFloat(), (y + height - 15).toFloat(), Color.WHITE, 10f, Fonts.REGULAR)
    }

    private fun drawModMenuExample(x: Float, y: Float, theme: Theme) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        val width = 90f
        val height = 56f
        var offsetY = 0f

        nvg.drawRoundedRect(x, y, width, height, 6f, theme.getNormalBackgroundColor())
        nvg.drawRoundedRectVarying(x, y, 12f, height, 6f, 0f, 6f, 0f, theme.getDarkBackgroundColor())

        for (i in 0..2) {
            nvg.drawRoundedRect(x + (15), y + offsetY + (6), width - (20), 12f, 2.5f, theme.getDarkBackgroundColor())
            nvg.drawRoundedRect(x + (17), y + offsetY + (7.5f), 9f, 9f, 2f, theme.getNormalBackgroundColor())

            offsetY += 16f
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        var offsetX = scroll.getValue()

        for (t in Theme.entries) {
            if (MouseUtils.isInside(mouseX, mouseY, (x + offsetX + 14).toDouble(), (y + 42).toDouble(), 90.0, 56.0) && mouseButton == 0) {
                currentTheme = t
            }

            offsetX += 102f
        }

        if (MouseUtils.isInside(mouseX, mouseY, (x + width - 86).toDouble(), (y + height - 26).toDouble(), 80.0, 20.0) && mouseButton == 0) {
            Shindo.Companion.getInstance().getColorManager().setTheme(currentTheme)
            fadeAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }
}
