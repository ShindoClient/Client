package com.shindoclient.management.screenshot

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class Screenshot(image: File) {
    val selectAnimation: SimpleAnimation = SimpleAnimation()

    val name: String
    val image: File?

    init {
        this.image = image
        this.name = image.getName().replace(".png", "")
    }
}
