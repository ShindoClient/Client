package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ImageSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO
import kotlin.concurrent.Volatile

class ImageDisplayMod: HUDMod(Lucide.Image, TranslateText.IMAGE_DISPLAY, TranslateText.IMAGE_DISPLAY_DESCRIPTION, "", false) {
	private val radiusSetting = NumberSetting(TranslateText.RADIUS, this, 6.0, 2.0, 64.0, true)
	private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)
	private val shadowSetting = BooleanSetting(TranslateText.SHADOW, this, false)
	private val imageSetting = ImageSetting(TranslateText.IMAGE, this)

	@Volatile private var imageWidth = 0
	@Volatile private var imageHeight = 0
	@Volatile private var loadedImage: File? = null
	private var prevImage: File? = null

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		val currentImage = imageSetting.getImage()
		if (currentImage != null && prevImage != currentImage) {
			prevImage = currentImage
			val loader = Thread(Runnable {
				try {
					val decoded = ImageIO.read(currentImage)
					if (decoded != null && prevImage == currentImage) {
						imageWidth = decoded.width
						imageHeight = decoded.height
						loadedImage = currentImage
					}
				} catch (e: IOException) {
				}
			}, "Shindo-ImageDisplay-Loader")
			loader.setDaemon(true)
			loader.start()
		} else if (currentImage == null) {
			prevImage = null
			loadedImage = null
		}

		val toDraw = loadedImage
		if (toDraw != null && imageWidth > 0 && imageHeight > 0) {
			var width = imageWidth
			var height = imageHeight

			if (width > 500 || height > 500) {
				if ((width < 1000 || height < 1000)) {
					width /= 2
					height /= 2
				}

				if ((width > 1000 || height > 1000)) {
					width /= 3
					height /= 3
				}
			}

			if (shadowSetting.isToggled()) {
				this.drawShadow(0f, 0f, width.toFloat(), height.toFloat(), radiusSetting.getValueFloat())
			}

			this.drawRoundedImage(toDraw, 0f, 0f, width.toFloat(), height.toFloat(), radiusSetting.getValueFloat(), alphaSetting.getValueFloat())

			this.setWidth(width)
			this.setHeight(height)
		}
	}
}
