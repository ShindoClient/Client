package com.shindoclient.management.screenshot

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class Screenshot {
	private val selectAnimation = SimpleAnimation()

	private val name: String
	private val image: File

	constructor(image: File) {
		this.image = image
		this.name = image.getName().replace(".png", "")
	}

	fun getSelectAnimation(): SimpleAnimation {
		return selectAnimation
	}

	fun getName(): String {
		return name
	}

	fun getImage(): File {
		return image
	}
}
