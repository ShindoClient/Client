package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.ColorUtils
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.management.screenshot.Screenshot
import com.shindoclient.management.screenshot.ScreenshotManager
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import org.lwjgl.input.Keyboard
import java.awt.Desktop
import java.io.IOException

class ScreenshotCategory(parent: GuiModMenu) : Category(parent, TranslateText.SCREENSHOT, LegacyIcon.CAMERA, false, true) {
    // todo: add delete confirm dialog
    private var currentScreenshot: Screenshot? = null

    private val leftAnimation = SimpleAnimation()
    private val rightAnimation = SimpleAnimation()
    private val trashAnimation = SimpleAnimation()

    override fun initCategory() {
        scroll.resetAll()
    }

    override fun initGui() {
        val screenshotManager: ScreenshotManager = Shindo.Companion.getInstance().getScreenshotManager()

        if (currentScreenshot == null && !screenshotManager.getScreenshots().isEmpty()) {
            currentScreenshot = screenshotManager.getScreenshots().get(0)
        }
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val screenshotManager = instance.getScreenshotManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val accentColor = colorManager.getCurrentColor()

        var addX = 42
        val addY = 12
        var offsetX = 0
        var index = 1

        screenshotManager.loadScreenshots()

        if (currentScreenshot == null && !screenshotManager.getScreenshots().isEmpty()) {
            currentScreenshot = screenshotManager.getScreenshots().get(0)
        }

        leftAnimation.setAnimation(if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), 42.0, this.getHeight()
                .toDouble())
        ) 1.0f else 0.0f, 16.0)
        rightAnimation.setAnimation(if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 42).toDouble(), this.getY()
                .toDouble(), 42.0, this.getHeight().toDouble())
        ) 1.0f else 0.0f, 16.0)

        if (currentScreenshot != null) {
            trashAnimation.setAnimation(if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + addX).toDouble(), (this.getY() + addY).toDouble(), (this.getWidth() - (addX * 2)).toDouble(), (this.getHeight() - (addY * 2) - 38).toDouble())) 1.0f else 0.0f, 16.0)

            nvg.drawRoundedImage(currentScreenshot!!.getImage(), (this.getX() + addX).toFloat(), (this.getY() + addY).toFloat(), (this.getWidth() - (addX * 2)).toFloat(), (this.getHeight() - (addY * 2) - 38).toFloat(), 6f)
            nvg.drawText(LegacyIcon.TRASH, (this.getX() + this.getWidth() - 59).toFloat(), (this.getY() + addY + 6).toFloat(), palette.getMaterialRed((trashAnimation.getValue() * 255).toInt()), 12f, Fonts.LEGACYICON)

            addX = 58

            nvg.drawRoundedRect((this.getX() + addX).toFloat(), (this.getY() + this.getHeight() - 40).toFloat(), (this.getWidth() - (addX * 2)).toFloat(), 30f, 6f, palette.getBackgroundColor(ColorType.DARK))

            nvg.save()
            nvg.translate(scroll.getValue(), 0f)

            for (s in screenshotManager.getScreenshots()) {
                val alpha = (s.getSelectAnimation().getValue() * 255).toInt()

                if (offsetX + scroll.getValue() + 30 > 0 && offsetX + scroll.getValue() < this.getWidth() - 100) {
                    nvg.drawRoundedRect((this.getX() + offsetX + 62).toFloat(), (this.getY() + this.getHeight() - 36).toFloat(), 23f, 23f, 5f, palette.getBackgroundColor(ColorType.NORMAL))

                    nvg.save()
                    nvg.scale((this.getX() + offsetX + 62).toFloat(), (this.getY() + this.getHeight() - 31).toFloat(), 0.07f)
                    nvg.drawImage(s.getImage(), (this.getX() + offsetX + 62).toFloat(), (this.getY() + this.getHeight() - 31).toFloat(), (16 * 20).toFloat(), (9 * 20).toFloat())
                    nvg.restore()

                    s.getSelectAnimation().setAnimation(if (currentScreenshot == s) 1.0f else 0.0f, 16.0)

                    nvg.drawGradientOutlineRoundedRect((this.getX() + offsetX + 62).toFloat(), (this.getY() + this.getHeight() - 36).toFloat(), 23f, 23f, 5f, s.getSelectAnimation()
                        .getValue() * 1.2f, ColorUtils.applyAlpha(accentColor.getColor1(), alpha), ColorUtils.applyAlpha(accentColor.getColor2(), alpha))
                }

                offsetX += 27
                index++
            }


            nvg.restore()

            nvg.drawRect(this.getX()
                .toFloat(), (this.getY() + this.getHeight() - 40).toFloat(), addX.toFloat(), 30f, palette.getBackgroundColor(ColorType.NORMAL))
            nvg.drawRect((this.getX() + this.getWidth() - addX).toFloat(), (this.getY() + this.getHeight() - 40).toFloat(), (addX - 14).toFloat(), 30f, palette.getBackgroundColor(ColorType.NORMAL))

            val leftValue = leftAnimation.getValue()
            val rightValue = rightAnimation.getValue()

            nvg.save()
            nvg.translate(10 - (leftValue * 10), 0f)

            nvg.drawRoundedRect((this.getX() + 20).toFloat(), this.getY() + (this.getHeight() / 2) - 30.5f, 12f, 24f, 4f, palette.getBackgroundColor(ColorType.DARK, (leftValue * 255).toInt()))
            nvg.drawText("<", this.getX() + 23f, this.getY() + (this.getHeight() / 2) - 22f, palette.getFontColor(ColorType.DARK, (leftValue * 255).toInt()), 9f, Fonts.SEMIBOLD)

            nvg.restore()

            nvg.save()
            nvg.translate(-10 + (rightValue * 10), 0f)

            nvg.drawRoundedRect((this.getX() + this.getWidth() - 32).toFloat(), this.getY() + (this.getHeight() / 2) - 30.5f, 12f, 24f, 4f, palette.getBackgroundColor(ColorType.DARK, (rightValue * 255).toInt()))
            nvg.drawText(">", (this.getX() + this.getWidth() - 29).toFloat(), this.getY() + (this.getHeight() / 2) - 22f, palette.getFontColor(ColorType.DARK, (rightValue * 255).toInt()), 9f, Fonts.SEMIBOLD)

            nvg.restore()
        } else {
            nvg.drawRoundedRect((this.getX() + addX).toFloat(), (this.getY() + addY).toFloat(), (this.getWidth() - (addX * 2)).toFloat(), (this.getHeight() - (addY * 2) - 38).toFloat(), 6f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawCenteredText(LegacyIcon.CAMERA, (this.getX() + addX + ((this.getWidth() - (addX * 2)) / 2)).toFloat(), (this.getY() + 68).toFloat(), palette.getFontColor(ColorType.NORMAL), 64f, Fonts.LEGACYICON)

            addX = 58

            nvg.drawRoundedRect((this.getX() + addX).toFloat(), (this.getY() + this.getHeight() - 40).toFloat(), (this.getWidth() - (addX * 2)).toFloat(), 30f, 6f, palette.getBackgroundColor(ColorType.DARK))
        }

        scroll.setMaxScroll((if (index > 12) (index - 12) * 27 else 0).toFloat())
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val screenshotManager: ScreenshotManager = Shindo.Companion.getInstance().getScreenshotManager()

        var offsetX = scroll.getValue().toInt()
        var addX = 42
        val addY = 12

        val inside = MouseUtils.isInside(mouseX, mouseY, (this.getX() + addX).toDouble(), (this.getY() + addY).toDouble(), (this.getWidth() - (addX * 2)).toDouble(), (this.getHeight() - (addY * 2) - 38).toDouble())
        val trash = MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 61).toDouble(), (this.getY() + addY + 4.5f).toDouble(), 16.0, 16.0)

        if (trash && mouseButton == 0) {
            var index = screenshotManager.getScreenshots().indexOf(currentScreenshot) - 1

            screenshotManager.delete(currentScreenshot)

            if (index < 0) {
                index = 0
            }

            if (screenshotManager.getScreenshots().isEmpty()) {
                currentScreenshot = null
            } else {
                currentScreenshot = screenshotManager.getScreenshots().get(index)
            }
        }

        addX = 58

        for (s in screenshotManager.getScreenshots()) {
            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + offsetX + 62).toDouble(), (this.getY() + this.getHeight() - 36).toDouble(), 23.0, 23.0) && mouseButton == 0 &&
                MouseUtils.isInside(mouseX, mouseY, (this.getX() + addX).toDouble(), (this.getY() + this.getHeight() - 40).toDouble(), (this.getWidth() - (addX * 2)).toDouble(), 30.0)
            ) {
                currentScreenshot = s
            }

            offsetX += 27
        }

        if (inside && !trash && mouseButton == 0 && currentScreenshot != null) {
            try {
                Desktop.getDesktop().open(currentScreenshot!!.getImage())
            } catch (e: IOException) {
            }
        }

        if (currentScreenshot != null && mouseButton == 0) {
            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 20).toDouble(), (this.getY() + (this.getHeight() / 2) - 30.5f).toDouble(), 12.0, 24.0)) {
                currentScreenshot = screenshotManager.getBackScreenshot(currentScreenshot)
            }

            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + this.getWidth() - 32).toDouble(), (this.getY() + (this.getHeight() / 2) - 30.5f).toDouble(), 12.0, 24.0)) {
                currentScreenshot = screenshotManager.getNextScreenshot(currentScreenshot)
            }
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        val screenshotManager: ScreenshotManager = Shindo.Companion.getInstance().getScreenshotManager()
        if (currentScreenshot == null) return
        if (keyCode == Keyboard.KEY_LEFT) {
            currentScreenshot = screenshotManager.getBackScreenshot(currentScreenshot)
        }
        if (keyCode == Keyboard.KEY_RIGHT) {
            currentScreenshot = screenshotManager.getNextScreenshot(currentScreenshot)
        }
    }
}
