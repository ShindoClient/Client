package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.animation.simple.SimpleAnimation

open class Background(val id: Int, private val name: String?) {
    val focusAnimation: SimpleAnimation = SimpleAnimation()

    open fun getName(): String {
        return if (name == null) "null" else name
    }
}
