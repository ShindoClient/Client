package com.shindoclient.ui

import com.shindoclient.Shindo
import com.shindoclient.utils.ColorUtils
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.animation.normal.Direction
import java.util.ArrayList

class ClickEffects {
    private val effects: ArrayList<ClickEffect> = ArrayList<ClickEffect>()
    private val removeEffects: ArrayList<ClickEffect?> = ArrayList<ClickEffect?>()

    init {
        instance = this
    }

    fun drawClickEffects() {
        for (ce in effects) {
            if (ce.isDone) {
                removeEffects.add(ce)
            }

            ce.draw()
        }

        effects.removeAll(removeEffects)
    }

    fun addClickEffect(mouseX: Int, mouseY: Int) {
        effects.add(ClickEffect(mouseX, mouseY))
    }

    private inner class ClickEffect(private val x: Int, private val y: Int) {
        private val animation: Animation

        init {
            this.animation = EaseBackIn(650, 1.0, 0.0f)
        }

        fun draw() {
            val instance: Shindo = Shindo.Companion.getInstance()
            val nvg = instance.getNanoVGManager()
            val currentColor = instance.getColorManager().getCurrentColor()

            nvg.setupAndDraw(Runnable {
                nvg.drawArc(x.toFloat(), y.toFloat(), animation.getValueFloat() * 8, 0f, 360f, 2f, ColorUtils.applyAlpha(currentColor.getInterpolateColor(0), (255 - (animation.getValueFloat() * 255)).toInt()))
            })
        }

        val isDone: Boolean
            get() = animation.isDone(Direction.FORWARDS)
    }

    companion object {
        private lateinit var  instance: ClickEffects
    }
}
