package com.shindoclient.management.profile.mainmenu.impl

import com.shindoclient.animation.simple.SimpleAnimation

open class Background {
    private var focusAnimation = SimpleAnimation()
    private var id: Int
    private var name: String?

    constructor(id: Int, name: String) {
        this.name = name
        this.id = id
    }

    fun getId(): Int {
        return id
    }

    fun getFocusAnimation(): SimpleAnimation {
        return focusAnimation
    }

    open fun getName(): String {
        return (if (name == null) "null" else name)!!
    }
}
