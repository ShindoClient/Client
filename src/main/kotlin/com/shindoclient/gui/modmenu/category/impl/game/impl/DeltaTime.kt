package com.shindoclient.gui.modmenu.category.impl.game.impl

class DeltaTime {
    private var lastTime: Long
    var deltaTime: Float = 0f
        private set

    init {
        lastTime = System.nanoTime()
    }

    fun update() {
        val currentTime = System.nanoTime()
        deltaTime = (currentTime - lastTime) / 1000000000.0f
        lastTime = currentTime
    }

    companion object {
        val instance: DeltaTime = DeltaTime()
    }
}