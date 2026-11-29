package com.shindoclient.utils


import java.lang.Float.floatToIntBits
import java.lang.Float.intBitsToFloat
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.min

@Suppress("UNUSED")
object MathUtils {
    fun isOdd(number: Int): Boolean {
        return number % 2 != 0
    }

    fun clamp(value: Float): Float {
        return if (value.toDouble() < 0.0) 0.0f else (if (value.toDouble() > 1.0) 1.0f else value)
    }

    fun clamp(number: Float, min: Float, max: Float): Float {
        return if (number < min) min else min(number, max)
    }

    fun interpolate(oldValue: Double, newValue: Double, interpolationValue: Double): Double {
        return (oldValue + (newValue - oldValue) * interpolationValue)
    }

    fun interpolateFloat(oldValue: Float, newValue: Float, interpolationValue: Double): Float {
        return interpolate(oldValue.toDouble(), newValue.toDouble(), interpolationValue.toFloat().toDouble()).toFloat()
    }

    fun interpolateInt(oldValue: Int, newValue: Int, interpolationValue: Double): Int {
        return interpolate(oldValue.toDouble(), newValue.toDouble(), interpolationValue.toFloat().toDouble()).toInt()
    }

    fun interpolateARGB(start: Int, end: Int, progress: Float): Int {
        val a = interpolateInt((start shr 24) and 0xFF, (end shr 24) and 0xFF, progress.toDouble())
        val r = interpolateInt((start shr 16) and 0xFF, (end shr 16) and 0xFF, progress.toDouble())
        val g = interpolateInt((start shr 8) and 0xFF, (end shr 8) and 0xFF, progress.toDouble())
        val b = interpolateInt(start and 0xFF, end and 0xFF, progress.toDouble())
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun isInRange(value: Float, min: Float, max: Float): Boolean {
        return value > min && value < max
    }

    fun sin(value: Double): Float {
        return kotlin.math.sin(value).toFloat()
    }

    fun cos(value: Double): Float {
        return kotlin.math.cos(value).toFloat()
    }

    fun lerp(f: Float, g: Float, h: Float): Float {
        return g + f * (h - g)
    }

    fun lerp(d: Double, e: Double, f: Double): Double {
        return e + d * (f - e)
    }

    fun fastInvSqrt(f: Float): Float {
        var f = f
        val g = 0.5f * f
        var i = floatToIntBits(f)
        i = 1597463007 - (i shr 1)
        f = intBitsToFloat(i)
        f *= 1.5f - g * f * f
        return f
    }

    fun fastInvCubeRoot(f: Float): Float {
        var i = floatToIntBits(f)
        i = 1419967116 - i / 3
        var g = intBitsToFloat(i)
        g = 0.6666667f * g + 1.0f / 3.0f * g * g * f
        g = 0.6666667f * g + 1.0f / 3.0f * g * g * f
        return g
    }

    fun roundToPlace(value: Double, places: Int): Double {
        require(places >= 0)

        var bd = BigDecimal(value)
        bd = bd.setScale(places, RoundingMode.HALF_UP)
        return bd.toDouble()
    }

    fun abs(value: Double): Double {
        return if (value >= 0.0f) value else -value
    }
}
