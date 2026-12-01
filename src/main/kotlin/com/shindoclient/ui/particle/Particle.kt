package com.shindoclient.ui.particle

import com.shindoclient.utils.TimerUtils
import net.minecraft.client.Minecraft
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.gui.ScaledResolution
import java.util.Random

class Particle(x: Int, y: Int) {
    private val mc: Minecraft = Minecraft.getMinecraft()
    private val timer: TimerUtils = TimerUtils()

    private var x: Float
    private var y: Float

    private val size: Float
    private val ySpeed = Random().nextInt(5).toFloat()
    private val xSpeed = Random().nextInt(5).toFloat()
    val height: Int = 0
    val width: Int = 0

    init {
        this.x = x.toFloat()
        this.y = y.toFloat()
        this.size = genRandom() + 0.4f
    }

    private fun lint1(f: Float): Float {
        return (1.02.toFloat() * (1.0f - f)) + (1.0.toFloat() * f)
    }

    private fun lint2(f: Float): Float {
        return 1.02.toFloat() + f * (1.0.toFloat() - 1.02.toFloat())
    }

    fun connect(x: Float, y: Float) {
        RenderUtils.connectPoints(this.x, this.y, x, y)
    }

    fun interpolation() {
        for (n in 0..64) {
            val f = n / 64.0f
            val p1 = lint1(f)
            val p2 = lint2(f)

            if (p1 != p2) {
                y -= f
                x -= f
            }
        }
    }

    fun fall() {
        val sr = ScaledResolution(mc)

        y = (y + ySpeed)
        x = (x + xSpeed)

        if (y > mc.displayHeight) {
            y = 1f
        }

        if (x > mc.displayWidth) {
            x = 1f
        }

        if (x < 1) {
            x = sr.scaledWidth.toFloat()
        }

        if (y < 1) {
            y = sr.scaledHeight.toFloat()
        }
    }

    private fun genRandom(): Float {
        return (0.3f + Math.random() * (0.6f - 0.3f + 1.0f)).toFloat()
    }

    fun getySpeed(): Float {
        return ySpeed
    }

    fun getxSpeed(): Float {
        return xSpeed
    }

    fun getX() = x
    fun getY() = y
    fun getTimer() = timer
    fun getSize() = size
}

