package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class CustomBackground : Background {

    private var trashAnimation = SimpleAnimation()
    private var image: File

    constructor(id: Int, name: String, image: File) : super(id, name) {
        this.image = image
    }

    fun getImage(): File {
        return image
    }

    fun getTrashAnimation(): SimpleAnimation {
        return trashAnimation
    }
}
