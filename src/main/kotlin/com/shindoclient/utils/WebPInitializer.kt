package com.shindoclient.utils

import javax.imageio.ImageIO

object WebPInitializer {

	private var initialized = false

	fun initialize() {
		if (initialized) return

		ImageIO.scanForPlugins()

		initialized = true
	}
}