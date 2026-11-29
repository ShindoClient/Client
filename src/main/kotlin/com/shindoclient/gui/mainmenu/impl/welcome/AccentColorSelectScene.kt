package com.shindoclient.gui.mainmenu.impl.welcome

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.color.AccentColor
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
import net.minecraft.util.ResourceLocation
import java.awt.Color
import kotlin.math.max

class AccentColorSelectScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0

    private var currentColor: AccentColor

    private var fadeAnimation: Animation? = null
    private val screenAlpha = ScreenAlpha()

    private val scroll = Scroll()

    init {
        currentColor = Shindo.Companion.getInstance().getColorManager().getColorByName("Default")
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)

        width = 280
        height = 172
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
            this.setCurrentScene(this.getSceneByClass(LastMessageScene::class.java))
        }
    }

    private fun drawNanoVG() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()

        var offsetX = 0
        var offsetY = 0
        var index = 1

        Blur.drawBlurMod(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 8f)
        nvg.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 8f, this.getBackgroundColor())
        nvg.drawCenteredText("Choose a accent color", (x + (width / 2)).toFloat(), (y + 14).toFloat(), Color.WHITE, 16f, Fonts.MEDIUM)
        nvg.drawRect(x.toFloat(), (y + 27).toFloat(), width.toFloat(), 1f, Color.WHITE)

        nvg.drawRoundedImage(ResourceLocation("shindo/backgrounds/example-vertical.png"), (x + width - 108).toFloat(), (y + 40).toFloat(), 96f, 96f, 6f)
        drawExampleHud((x + width - 96).toFloat(), y + 70.5f, currentColor)

        scroll.onScroll()
        scroll.onAnimation()

        nvg.save()
        nvg.scissor(x.toFloat(), (y + 28).toFloat(), width.toFloat(), (height - 28).toFloat())
        nvg.translate(0f, scroll.getValue())

        for (color in colorManager.getColors()) {
            nvg.drawGradientRoundedRect((x + offsetX + 10).toFloat(), (y + offsetY + 40).toFloat(), 32f, 32f, 6f, color.getColor1(), color.getColor2())

            color.getAnimation().setAnimation(if (color == currentColor) 1.0f else 0.0f, 16.0)

            nvg.drawCenteredText(LegacyIcon.CHECK, (x + offsetX + 10 + (32 / 2)).toFloat(), (y + offsetY + 40 + 16).toFloat(), Color(255, 255, 255, (color.getAnimation()
                .getValue() * 255).toInt()), 16f, Fonts.LEGACYICON)

            offsetX += 40

            if (index % 4 == 0) {
                offsetX = 0
                offsetY += 40
            }

            index++
        }

        scroll.setMaxScroll(max(0, offsetY - (height - 82)).toFloat())

        nvg.restore()

        nvg.drawRoundedRect((x + width - 108).toFloat(), (y + height - 26).toFloat(), 96f, 20f, 6f, this.getBackgroundColor())
        nvg.drawCenteredText("Next", (x + width - 108 + (96 / 2)).toFloat(), (y + height - 15).toFloat(), Color.WHITE, 10f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val colorManager = instance.getColorManager()

        var offsetX = 0
        var offsetY = scroll.getValue().toInt()
        var index = 1

        for (color in colorManager.getColors()) {
            if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + 28).toDouble(), width.toDouble(), (height - 28).toDouble())
                && MouseUtils.isInside(mouseX, mouseY, (x + offsetX + 10).toDouble(), (y + offsetY + 40).toDouble(), 32.0, 32.0) && mouseButton == 0
            ) {
                currentColor = color
            }

            offsetX += 40

            if (index % 4 == 0) {
                offsetX = 0
                offsetY += 40
            }

            index++
        }

        if (MouseUtils.isInside(mouseX, mouseY, (x + width - 86).toDouble(), (y + height - 26).toDouble(), 80.0, 20.0) && mouseButton == 0) {
            Shindo.Companion.getInstance().getColorManager().setCurrentColor(currentColor)
            fadeAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }

    private fun drawExampleHud(x: Float, y: Float, accentColor: AccentColor) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        val width = 71f
        val height = 34f

        nvg.drawGradientRoundedRect(x, y, width, height, 5f, ColorUtils.applyAlpha(accentColor.getColor1(), 220),
            ColorUtils.applyAlpha(accentColor.getColor2(), 220))

        nvg.drawText("X: 190", x + 3.9f, y + 3.9f, Color.WHITE, 6.42f, Fonts.REGULAR)
        nvg.drawText("Y: 60", x + 3.9f, y + 3.9f + 7, Color.WHITE, 6.42f, Fonts.REGULAR)
        nvg.drawText("Z: 20", x + 3.9f, y + 3.9f + 14, Color.WHITE, 6.42f, Fonts.REGULAR)
        nvg.drawText("Biome: Plains", x + 3.9f, y + 3.9f + 21, Color.WHITE, 6.42f, Fonts.REGULAR)
    }
}
