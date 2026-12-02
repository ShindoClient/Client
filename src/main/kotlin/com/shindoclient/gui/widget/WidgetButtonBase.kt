package com.shindoclient.gui.widget

import com.shindoclient.management.nanovg.NanoVGManager
import eu.shoroa.contrib.animation.Animate
import eu.shoroa.contrib.animation.Easing
import java.util.function.Supplier


abstract class WidgetButtonBase : Widget {
    private val onClick: Runnable
    protected var isHovered: Boolean = false

    var wasClicked: Boolean = false

    /**
     * 0 = left click,
     * 1 = right click,
     * 2 = middle click
     */
    var actionButton: Int = 0

    val hoverAnimation: Animate = Animate(5f, Easing.EXPO_OUT).easeIf(Supplier { isHovered })
    val clickAnimation: Animate = Animate(8f, Easing.QUINT_OUT).easeIf(Supplier { wasClicked })

    constructor(x: Float, y: Float, width: Float, height: Float, onClick: Runnable) : super(x, y, width, height) {

        this.onClick = onClick
    }

    override fun render(renderer: NanoVGManager, mouseX: Float, mouseY: Float) {
        isHovered = isHovered(mouseX, mouseY)

        hoverAnimation.update()
        clickAnimation.update()
    }

    override fun mouseClicked(mouseX: Float, mouseY: Float, button: Int): Boolean {
        if (isHovered) {
            if (button == actionButton) {
                if (!wasClicked) {
                    wasClicked = true
                    return true
                }
            }
        }
        return false
    }

    override fun mouseReleased(mouseX: Float, mouseY: Float, button: Int): Boolean {
        if (isHovered) {
            if (wasClicked) {
                if (button == actionButton) {
                    onClick.run()
                    wasClicked = false
                    return true
                }
            }
        } else {
            wasClicked = false
        }
        return false
    }
}
