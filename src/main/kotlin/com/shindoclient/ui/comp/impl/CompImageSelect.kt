package com.shindoclient.ui.comp.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.ui.comp.Comp
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.management.mods.settings.impl.ImageSetting
import com.shindoclient.utils.Multithreading
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.file.FileManager
import com.shindoclient.utils.file.FileUtils
import java.awt.Color
import java.io.File
import java.io.IOException

class CompImageSelect : Comp {
    private val imageSetting: ImageSetting

    constructor(x: Float, y: Float, imageSetting: ImageSetting) : super(x, y) {
        this.imageSetting = imageSetting
    }

    constructor(imageSetting: ImageSetting) : super(0f, 0f) {
        this.imageSetting = imageSetting
    }

    override fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val accentColor = colorManager.getCurrentColor()
        val palette = colorManager.getPalette()

        val name = if (imageSetting.getImage() == null) TranslateText.NONE.getText() else imageSetting.getImage().getName()
        val nameWidth = nvg.getTextWidth(name, 9f, Fonts.REGULAR)

        nvg.drawGradientRoundedRect(this.getX(), this.getY(), 16f, 16f, 4f, accentColor.getColor1(), accentColor.getColor2())
        nvg.drawText(name, this.getX() - nameWidth - 5, this.getY() + 4, palette.getFontColor(ColorType.DARK), 9f, Fonts.REGULAR)
        nvg.drawCenteredText(LegacyIcon.FOLDER, this.getX() + 8, this.getY() + 2.5f + 5, Color.WHITE, 10f, Fonts.LEGACYICON)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), 16.0, 16.0) && mouseButton == 0) {
            Multithreading.runAsync(Runnable {
                val image = FileUtils.selectImageFile()
                if (image != null) {
                    val fileManager: FileManager = Shindo.Companion.getInstance().getFileManager()
                    val cacheDir = File(fileManager.getCacheDir(), "custom-image")

                    fileManager.createDir(cacheDir)

                    val newImage = File(cacheDir, image.getName())

                    try {
                        FileUtils.copyFile(image, newImage)
                    } catch (e: IOException) {
                    }

                    imageSetting.setImage(newImage)
                }
            })
        }
    }
}
