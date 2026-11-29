package com.shindoclient.gui.mainmenu.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.Multithreading
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import eu.shoroa.contrib.render.Blur
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import com.shindoclient.utils.Sound
import com.shindoclient.animation.normal.easing.EaseInOutCirc
import com.shindoclient.management.profile.mainmenu.impl.DefaultBackground
import com.shindoclient.management.profile.mainmenu.impl.PanoramaBackground
import com.shindoclient.management.profile.mainmenu.impl.CustomBackground
import com.shindoclient.animation.normal.Direction
import com.shindoclient.utils.file.FileUtils
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.io.File
import java.io.IOException
import java.lang.Exception
import kotlin.math.min

class BackgroundScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private var introAnimation: Animation? = null
    private val screenAnimation = ScreenAnimation()
    private val scroll = Scroll()

    override fun initScene() {
        introAnimation = EaseInOutCirc(250, 1.0)
        introAnimation!!.setDirection(Direction.FORWARDS)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        screenAnimation.wrap(Runnable { drawNanoVG(mouseX, mouseY, sr, instance, nvg) }, 0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight()
            .toFloat(), 2 - introAnimation!!.getValueFloat(), min(introAnimation!!.getValueFloat(), 1f), false)
        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            this.setCurrentScene(this.getSceneByClass(MainScene::class.java))
        }
    }

    private fun drawNanoVG(mouseX: Int, mouseY: Int, sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager) {
        val backgroundManager = instance.getProfileManager().getBackgroundManager()
        val palette = instance.getColorManager().getPalette()

        val acWidth = 240
        val acHeight = 148
        val acX = sr.getScaledWidth() / 2 - (acWidth / 2)
        val acY = sr.getScaledHeight() / 2 - (acHeight / 2)
        var offsetX = 0
        var offsetY = 0
        var index = 1
        var prevIndex = 1

        scroll.onScroll()
        scroll.onAnimation()

        Blur.drawBlurMod(acX.toFloat(), acY.toFloat(), acWidth.toFloat(), acHeight.toFloat(), 8f)
        nvg.drawRoundedRect(acX.toFloat(), acY.toFloat(), acWidth.toFloat(), acHeight.toFloat(), 8f, this.getBackgroundColor())
        nvg.drawCenteredText(TranslateText.SELECT_BACKGROUND.getText(), (acX + (acWidth / 2)).toFloat(), (acY + 15).toFloat(), Color.WHITE, 14f, Fonts.SEMIBOLD)

        nvg.save()
        nvg.scissor(acX.toFloat(), (acY + 25).toFloat(), acWidth.toFloat(), (acHeight - 25).toFloat())
        nvg.translate(0f, scroll.getValue())

        for (bg in backgroundManager.getBackgrounds()) {
            val isSelected = backgroundManager.getCurrentBackground() == bg
            val itemX = (acX + 11 + offsetX).toFloat()
            val itemY = (acY + 35 + offsetY).toFloat()
            val itemWidth = 102.5f
            val itemHeight = 57.5f

            // Draw selection highlight and glow effect
            if (isSelected) {
                // Outer glow
                nvg.drawGradientShadow(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7f, Color(255, 255, 255, 180), Color(255, 255, 255, 180))
                // Inner highlight
                nvg.drawRoundedRect(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7f, Color(255, 255, 255, 180))
            }

            // Hover effect
            if (MouseUtils.isInside(mouseX, mouseY, itemX.toDouble(), (itemY + scroll.getValue()).toDouble(), itemWidth.toDouble(), itemHeight.toDouble())) {
                nvg.drawRoundedRect(itemX - 1, itemY - 1, itemWidth + 2, itemHeight + 2, 7f, Color(255, 255, 255, 100))
            }

            if (bg is DefaultBackground) {
                val defBackground = bg

                if (bg.getId() == 999) {
                    nvg.drawRoundedRect((acX + 11 + offsetX).toFloat(), (acY + 35 + offsetY).toFloat(), 102.5f, 57.5f, 6f, Color.BLACK)
                    nvg.drawCenteredText(LegacyIcon.PLUS, acX + 10 + offsetX + (102.5f / 2), acY + 42.5f + offsetY + 13, Color.WHITE, 26f, Fonts.LEGACYICON)
                } else {
                    nvg.drawRoundedImage(defBackground.getImage(), (acX + 11 + offsetX).toFloat(), (acY + 35 + offsetY).toFloat(), 102.5f, 57.5f, 6f)
                }
            }

            if (bg is PanoramaBackground) {
                val defBackground = bg
                nvg.drawRoundedImage(defBackground.getImage(), (acX + 11 + offsetX).toFloat(), (acY + 35 + offsetY).toFloat(), 102.5f, 57.5f, 6f)
            }

            if (bg is CustomBackground) {
                val cusBackground = bg

                cusBackground.getTrashAnimation()
                    .setAnimation(if (MouseUtils.isInside(mouseX, mouseY, (acX + 11 + offsetX).toDouble(), (acY + 35 + offsetY + scroll.getValue()).toDouble(), 102.5, 57.5)) 1.0f else 0.0f, 16.0)

                nvg.drawRoundedImage(cusBackground.getImage(), (acX + 11 + offsetX).toFloat(), (acY + 35 + offsetY).toFloat(), 102.5f, 57.5f, 6f)
                nvg.drawText(LegacyIcon.TRASH, (acX + offsetX + 100).toFloat(), (acY + 38 + offsetY).toFloat(), palette.getMaterialRed((cusBackground.getTrashAnimation()
                    .getValue() * 255).toInt()), 10f, Fonts.LEGACYICON)
            }

            nvg.drawRoundedRectVarying((acX + offsetX + 11).toFloat(), acY + offsetY + 76.5f, 102.5f, 16f, 0f, 0f, 6f, 6f, this.getBackgroundColor())
            nvg.drawCenteredText(bg.getName(), acX + offsetX + 11 + (102.5f / 2), (acY + offsetY + 85).toFloat(), Color.WHITE, 10f, Fonts.REGULAR)

            offsetX += 115

            if (index % 2 == 0) {
                offsetY += 70
                offsetX = 0
                prevIndex++
            }

            index++
        }

        nvg.restore()

        scroll.setMaxScroll(if (prevIndex == 1) 0f else offsetY - (70 / 1.56f) - (if (index % 2 == 1) 70 else 0))
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.Companion.getInstance()
        val fileManager = instance.getFileManager()
        val backgroundManager = instance.getProfileManager().getBackgroundManager()

        val acWidth = 240
        val acHeight = 148
        val acX = sr.getScaledWidth() / 2 - (acWidth / 2)
        val acY = sr.getScaledHeight() / 2 - (acHeight / 2)
        var offsetX = 0
        var offsetY = (0 + scroll.getValue()).toInt()
        var index = 1

        if (!MouseUtils.isInside(mouseX, mouseY, acX.toDouble(), acY.toDouble(), acWidth.toDouble(), acHeight.toDouble()) && !MouseUtils.isInside(mouseX, mouseY, (sr.getScaledWidth() - 28 - 28).toDouble(), 6.0, 22.0, 22.0)) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }

        for (bg in backgroundManager.getBackgrounds()) {
            if (mouseButton == 0) {
                if (MouseUtils.isInside(mouseX, mouseY, (acX + 11 + offsetX).toDouble(), (acY + 35 + offsetY).toDouble(), 102.5, 57.5)) {
                    if (bg.getId() == 999) {
                        Multithreading.runAsync(Runnable {
                            val file = FileUtils.selectImageFile()
                            val bgCacheDir = File(fileManager.getCacheDir(), "background")
                            if (file != null && bgCacheDir.exists() && file.exists() && FileUtils.getExtension(file) == "png") {
                                val destFile = File(bgCacheDir, file.getName())

                                try {
                                    FileUtils.copyFile(file, destFile)
                                    backgroundManager.addCustomBackground(destFile)
                                } catch (ignored: IOException) {
                                }
                            }
                        })
                    } else {
                        if (bg is PanoramaBackground) {
                            try {
                                Sound.Companion.play("shindo/audio/error.wav", false)
                            } catch (ignored: Exception) {
                            }
                        } else {
                            backgroundManager.setCurrentBackground(bg)
                        }
                    }
                }

                if (bg is CustomBackground && MouseUtils.isInside(mouseX, mouseY, (acX + offsetX + 98).toDouble(), (acY + 35.5f + offsetY).toDouble(), 14.0, 14.0)) {
                    val cusBackground = bg

                    if (backgroundManager.getCurrentBackground() == cusBackground) {
                        backgroundManager.setCurrentBackground(backgroundManager.getBackgroundById(0))
                    }

                    backgroundManager.removeCustomBackground(cusBackground)
                }
            }

            offsetX += 115

            if (index % 2 == 0) {
                offsetY += 70
                offsetX = 0
            }

            index++
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }
}