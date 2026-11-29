package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import eu.shoroa.contrib.render.Blur
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import net.minecraft.client.gui.GuiScreen
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.animation.normal.Direction
import com.shindoclient.management.color.palette.ColorType
import org.lwjgl.input.Keyboard
import java.io.IOException
import kotlin.math.min

class GuiQuickPlay : GuiScreen() {
    private val scroll = Scroll()

    var sr: ScaledResolution? = null

    private var introAnimation: Animation? = null
    private val screenAnimation = ScreenAnimation()
    private var sceneChangeAnimation: Animation? = null

    private var currentQuickPlay: QuickPlay? = null
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0

    override fun initGui() {
        sr = ScaledResolution(mc)

        val addX = 190
        val addY = 110

        x = (sr!!.getScaledWidth() / 2) - addX
        y = (sr!!.getScaledHeight() / 2) - addY
        width = addX * 2
        height = addY * 2

        introAnimation = EaseBackIn(320, 1.0, 2.0f)
        introAnimation!!.setDirection(Direction.FORWARDS)
        sceneChangeAnimation = SmoothStepAnimation(260, 1.0)
        sceneChangeAnimation!!.setValue(1.0)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        Blur.drawScreen(nvg, sr, introAnimation!!.getValueFloat() * 5)

        screenAnimation.wrap(Runnable {
            nvg.drawShadow(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 12f)
        }, 2 - introAnimation!!.getValueFloat(), min(introAnimation!!.getValueFloat(), 1f))

        screenAnimation.wrap(Runnable { drawNanoVG() }, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 2 - introAnimation!!.getValueFloat(), min(introAnimation!!.getValueFloat(), 1f), true)

        super.drawScreen(mouseX, mouseY, partialTicks)
    }

    private fun drawNanoVG() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val palette = instance.getColorManager().getPalette()
        val quickPlayManager = instance.getQuickPlayManager()

        var offsetX = 0
        var offsetY = 0
        var index = 1

        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            mc.displayGuiScreen(null)
        }

        if (sceneChangeAnimation!!.isDone(Direction.FORWARDS)) {
            currentQuickPlay = null
        }

        nvg.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 12f, palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawCenteredText("Choose a " + (if (currentQuickPlay != null) "Mode" else "Game"), (x + (width / 2)).toFloat(), (y + 16).toFloat(), palette.getFontColor(ColorType.DARK), 15f, Fonts.MEDIUM)

        nvg.save()
        nvg.translate(-(600 - (sceneChangeAnimation!!.getValue() * 600)).toFloat(), 0f)

        for (q in quickPlayManager.getQuickPlays()) {
            nvg.drawRoundedRect((x + 15 + offsetX).toFloat(), (y + 42 + offsetY).toFloat(), 110f, 42f, 6f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawRoundedImage(q.getIcon(), (x + 20 + offsetX).toFloat(), (y + 47 + offsetY).toFloat(), 32f, 32f, 6f)

            nvg.drawText(q.getName(), (x + 58 + offsetX).toFloat(), (y + 50 + offsetY).toFloat(), palette.getFontColor(ColorType.DARK), 10f, Fonts.MEDIUM)

            offsetX += 120

            if (index % 3 == 0) {
                offsetX = 0
                offsetY += 52
            }

            index++
        }

        nvg.restore()

        nvg.save()
        nvg.translate((sceneChangeAnimation!!.getValue() * 600).toFloat(), 0f)

        if (currentQuickPlay != null) {
            var prevIndex = 0

            index = 1
            offsetX = 0
            offsetY = 0

            scroll.onScroll()
            scroll.onAnimation()

            nvg.scissor(x.toFloat(), (y + 29).toFloat(), width.toFloat(), height.toFloat())
            nvg.translate(0f, scroll.getValue())

            nvg.drawRoundedImage(currentQuickPlay!!.getIcon(), (x + (width / 2) - (46 / 2)).toFloat(), (y + 30 + 10).toFloat(), 46f, 46f, 6f)
            nvg.drawCenteredText(currentQuickPlay!!.getName(), (x + (width / 2)).toFloat(), (y + 100).toFloat(), palette.getFontColor(ColorType.DARK), 12f, Fonts.MEDIUM)

            for (c in currentQuickPlay!!.getCommands()) {
                nvg.drawRoundedRect((x + 15 + offsetX).toFloat(), (y + 80 + 32 + offsetY).toFloat(), 110f, 20f, 6f, palette.getBackgroundColor(ColorType.DARK))
                nvg.drawCenteredText(c.getName(), (x + 15 + offsetX + (110 / 2)).toFloat(), y + 80 + 43f + offsetY, palette.getFontColor(ColorType.NORMAL), 9f, Fonts.REGULAR)

                offsetX += 120

                if (index % 3 == 0) {
                    offsetY += 30
                    offsetX = 0
                    prevIndex++
                }

                index++
            }

            scroll.setMaxScroll(if (prevIndex <= 3) 0f else (((prevIndex + (if ((prevIndex % 3).toFloat() == 0f) 0.5f else 0f)) * 30) / 1.48f) - 30)
        }

        nvg.restore()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val quickPlayManager = instance.getQuickPlayManager()

        var offsetX = 0
        var offsetY = 0
        var index = 1

        try {
            super.mouseClicked(mouseX, mouseY, mouseButton)
        } catch (e: IOException) {
        }

        if (currentQuickPlay == null) {
            for (q in quickPlayManager.getQuickPlays()) {
                if (MouseUtils.isInside(mouseX, mouseY, (x + 15 + offsetX).toDouble(), (y + 42 + offsetY).toDouble(), 110.0, 42.0) && mouseButton == 0) {
                    scroll.resetAll()
                    currentQuickPlay = q
                    sceneChangeAnimation!!.setDirection(Direction.BACKWARDS)
                    return
                }

                offsetX += 120

                if (index % 3 == 0) {
                    offsetX = 0
                    offsetY += 52
                }

                index++
            }
        } else {
            index = 1
            offsetX = 0
            offsetY = (0 + scroll.getValue()).toInt()

            for (c in currentQuickPlay!!.getCommands()) {
                if (MouseUtils.isInside(mouseX, mouseY, (x + 15 + offsetX).toDouble(), (y + 80 + 32 + offsetY).toDouble(), 110.0, 20.0) && mouseButton == 0 && sceneChangeAnimation!!.isDone(Direction.BACKWARDS)) {
                    mc.thePlayer.sendChatMessage(c.getCommand())
                }

                offsetX += 120

                if (index % 3 == 0) {
                    offsetY += 30
                    offsetX = 0
                }

                index++
            }
        }

        if (!MouseUtils.isInside(mouseX, mouseY, x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble())) {
            handleExit()
        }
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            handleExit()
        }
    }

    private fun handleExit() {
        if (currentQuickPlay != null) {
            sceneChangeAnimation!!.setDirection(Direction.FORWARDS)
        } else {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }

    override fun doesGuiPauseGame(): Boolean {
        return false
    }
}
