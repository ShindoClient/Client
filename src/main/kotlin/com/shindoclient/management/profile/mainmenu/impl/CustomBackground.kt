package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.animation.simple.SimpleAnimation
import java.io.File

class CustomBackground(id: Int, name: String?, val image: File?) : Background(id, name) {
    val trashAnimation: SimpleAnimation = SimpleAnimation()
}
