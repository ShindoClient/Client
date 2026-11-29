package com.shindoclient.ui.comp

open class Comp(var x: Float, var y: Float) {
    open fun draw(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}
}
