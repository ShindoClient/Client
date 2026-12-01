package com.shindoclient.ui.comp

open class Comp {

    private var x: Float
    private var y: Float

    constructor(x: Float,  y: Float) {
        this.x = x
        this.y = y
    }

    open fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    fun getX() = x
    fun setX(x: Float) {
        this.x = x
    }

    fun getY() = y
    fun setY(y: Float) {
        this.y = y
    }
}
