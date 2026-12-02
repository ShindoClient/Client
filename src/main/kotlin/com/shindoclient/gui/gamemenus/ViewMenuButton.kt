package com.shindoclient.gui.gamemenus

import com.shindoclient.utils.mouse.MouseUtils.isInside
import java.awt.Color


class ViewMenuButton {
    private val icon: String
    private val hoverColor: Color
    private val defaultColor: Color
    private val onClick: Runnable?

    constructor(icon: String, hoverColor: Color, onClick: Runnable) : this(icon, hoverColor, Color(255, 255, 255), onClick)


    constructor(icon: String, hoverColor: Color, defaultColor: Color, onClick: Runnable) {
        this.icon = icon
        this.hoverColor = hoverColor
        this.defaultColor = defaultColor
        this.onClick = onClick
    }

    fun isHovered(mouseX: Int, mouseY: Int, x: Float, y: Float, size: Float): Boolean {
        return isInside(mouseX, mouseY, x.toDouble(), y.toDouble(), size.toDouble(), size.toDouble())
    }

    fun execute() {
        onClick?.run()

    }

    fun getIcon(): String {
        return icon
    }

    fun getHoverColor(): Color {
        return hoverColor
    }

    fun getDefaultColor(): Color {
        return defaultColor
    }
}