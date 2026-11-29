package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ImageSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO

class ImageDisplayMod : HUDMod(Icons.IMAGE_24, TranslateText.IMAGE_DISPLAY, TranslateText.IMAGE_DISPLAY_DESCRIPTION, "", false) {
    private val radiusSetting = NumberSetting(TranslateText.RADIUS, this, 6.0, 2.0, 64.0, true)
    private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)
    private val shadowSetting = BooleanSetting(TranslateText.SHADOW, this, false)
    private val imageSetting = ImageSetting(TranslateText.IMAGE, this)

    private var image: BufferedImage? = null
    private var prevImage: File? = null

    @EventTarget fun onRender2D(event: EventNVG?) {
        val nvg: NanoVGManager? = Shindo.Companion.getInstance().getNanoVGManager()
        if (imageSetting.getImage() != null && prevImage !== imageSetting.getImage()) {
            prevImage = imageSetting.getImage()

            try {
                image = ImageIO.read(imageSetting.getImage())
            } catch (e: IOException) {
            }
        }

        if (image != null) {
            var width = image!!.getWidth()
            var height = image!!.getHeight()

            if (width > 500 || height > 500) {
                if ((width < 1000 || height < 1000)) {
                    width = width / 2
                    height = height / 2
                }

                if ((width > 1000 || height > 1000)) {
                    width = width / 3
                    height = height / 3
                }
            }

            if (shadowSetting.isToggled()) {
                this.drawShadow(0f, 0f, width.toFloat(), height.toFloat(), radiusSetting.getValueFloat())
            }

            this.drawRoundedImage(imageSetting.getImage(), 0f, 0f, width.toFloat(), height.toFloat(), radiusSetting.getValueFloat(), alphaSetting.getValueFloat())

            this.setWidth(width)
            this.setHeight(height)
        }
    }
}
