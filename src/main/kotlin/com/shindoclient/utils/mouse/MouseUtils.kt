package com.shindoclient.utils.mouse

object MouseUtils {

    fun isInside(mouseX: Int, mouseY: Int, x: Double, y: Double, width: Double, height: Double): Boolean {
        return (mouseX > x && mouseX < (x + width)) && (mouseY > y && mouseY < (y + height))
    }

    fun MouseUtils.isInside(mouseX: Number, mouseY: Number, x: Number, y: Number, width: Number, height: Number): Boolean =
        isInside(mouseX.toInt(), mouseY.toInt(), x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble())

    fun MouseUtils.isInside(mouseX: Any, mouseY: Any, x: Any, y: Any, width: Any, height: Any): Boolean =
        isInside(mouseX as Int, mouseY as Int, x as Double, y as Double, width as Double, height as Double)


}

