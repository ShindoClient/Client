package com.shindoclient.gui.gamemenus

import com.shindoclient.utils.mouse.MouseUtils
import java.awt.Color

class ViewMenuButton(val icon: String?, val hoverColor: Color?, val defaultColor: Color?, private val onClick: Runnable?) {
    constructor(icon: String?, hoverColor: Color?, onClick: Runnable?) : this(icon, hoverColor, Color(255, 255, 255), onClick)

    fun isHovered(mouseX: Int, mouseY: Int, x: Float, y: Float, size: Float): Boolean {
        return MouseUtils.isInside(mouseX, mouseY, x.toDouble(), y.toDouble(), size.toDouble(), size.toDouble())
    }

    fun execute() {
        if (onClick != null) {
            onClick.run()
        }
    }
}