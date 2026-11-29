package com.shindoclient.utils.vector

import com.shindoclient.utils.MathUtils
import java.lang.Float.floatToIntBits

import java.lang.StringBuilder
import java.lang.UnsupportedOperationException
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2

@Suppress("UNUSED")
class Quaternion {
    private var i: Float
    private var j: Float
    private var k: Float
    private var r: Float

    constructor(f: Float, g: Float, h: Float, i: Float) {
        this.i = f
        this.j = g
        this.k = h
        this.r = i
    }
    
    @SafeVarargs
    constructor(vector3f: Vector3f, f: Float, bl: Boolean) {
        var f = f
        if (bl) {
            f *= 0.017453292f
        }

        val g: Float = sin(f / 2.0f)
        this.i = vector3f.x() * g
        this.j = vector3f.y() * g
        this.k = vector3f.z() * g
        this.r = cos(f / 2.0f)
    }

    constructor(f: Float, g: Float, h: Float, bl: Boolean) {
        var f = f
        var g = g
        var h = h
        if (bl) {
            f *= 0.017453292f
            g *= 0.017453292f
            h *= 0.017453292f
        }
        val i: Float = sin(0.5f * f)
        val j: Float = cos(0.5f * f)
        val k: Float = sin(0.5f * g)
        val l: Float = cos(0.5f * g)
        val m: Float = sin(0.5f * h)
        val n: Float = cos(0.5f * h)
        this.i = i * l * n + j * k * m
        this.j = j * k * n - i * l * m
        this.k = i * k * n + j * l * m
        this.r = j * l * n - i * k * m
    }

    constructor(quaternion: Quaternion) {
        this.i = quaternion.i
        this.j = quaternion.j
        this.k = quaternion.k
        this.r = quaternion.r
    }

    fun toXYZ(): Vector3f {
        val f = r() * r()
        val g = i() * i()
        val h = j() * j()
        val i = k() * k()
        val j = f + g + h + i
        val k = 2.0f * r() * i() - 2.0f * j() * k()
        val l = asin((k / j).toDouble()).toFloat()
        if (abs(k) > 0.999f * j) return Vector3f(2.0f * atan2(i().toDouble(), r().toDouble()).toFloat(), l, 0.0f)
        return Vector3f(atan2((2.0f * j() * k() + 2.0f * i() * r()).toDouble(), (f - g - h + i).toDouble()).toFloat(), l,

            atan2((2.0f * i() * j() + 2.0f * r() * k()).toDouble(), (f + g - h - i).toDouble()).toFloat())
    }

    fun toXYZDegrees(): Vector3f {
        val vector3f = toXYZ()
        return Vector3f(Math.toDegrees(vector3f.x().toDouble()).toFloat(), Math.toDegrees(vector3f.y().toDouble()).toFloat(),
            Math.toDegrees(vector3f.z().toDouble()).toFloat())
    }

    fun toYXZ(): Vector3f {
        val f = r() * r()
        val g = i() * i()
        val h = j() * j()
        val i = k() * k()
        val j = f + g + h + i
        val k = 2.0f * r() * i() - 2.0f * j() * k()
        val l = asin((k / j).toDouble()).toFloat()
        if (abs(k) > 0.999f * j) return Vector3f(l, 2.0f * atan2(j().toDouble(), r().toDouble()).toFloat(), 0.0f)
        return Vector3f(l,

            atan2((2.0f * i() * k() + 2.0f * j() * r()).toDouble(), (f - g - h + i).toDouble()).toFloat(),
            atan2((2.0f * i() * j() + 2.0f * r() * k()).toDouble(), (f - g + h - i).toDouble()).toFloat())
    }

    fun toYXZDegrees(): Vector3f {
        val vector3f = toYXZ()
        return Vector3f(Math.toDegrees(vector3f.x().toDouble()).toFloat(), Math.toDegrees(vector3f.y().toDouble()).toFloat(),
            Math.toDegrees(vector3f.z().toDouble()).toFloat())
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        val quaternion = other as Quaternion
        if (quaternion.i.compareTo(this.i) != 0) return false
        if (quaternion.j.compareTo(this.j) != 0) return false
        if (quaternion.k.compareTo(this.k) != 0) return false
        return (quaternion.r.compareTo(this.r) == 0)
    }

    override fun hashCode(): Int {
        var i = floatToIntBits(this.i)
        i = 31 * i + floatToIntBits(this.j)
        i = 31 * i + floatToIntBits(this.k)
        i = 31 * i + floatToIntBits(this.r)
        return i
    }

    override fun toString(): String {
        val stringBuilder = StringBuilder()
        stringBuilder.append("Quaternion[").append(r()).append(" + ")
        stringBuilder.append(i()).append("i + ")
        stringBuilder.append(j()).append("j + ")
        stringBuilder.append(k()).append("k]")
        return stringBuilder.toString()
    }

    fun i(): Float {
        return this.i
    }

    fun j(): Float {
        return this.j
    }

    fun k(): Float {
        return this.k
    }

    fun r(): Float {
        return this.r
    }

    fun mul(quaternion: Quaternion) {
        val f = i()
        val g = j()
        val h = k()
        val i = r()
        val j = quaternion.i()
        val k = quaternion.j()
        val l = quaternion.k()
        val m = quaternion.r()
        this.i = i * j + f * m + g * l - h * k
        this.j = i * k - f * l + g * m + h * j
        this.k = i * l + f * k - g * j + h * m
        this.r = i * m - f * j - g * k - h * l
    }

    fun mul(f: Float) {
        this.i *= f
        this.j *= f
        this.k *= f
        this.r *= f
    }

    fun conj() {
        this.i = -this.i
        this.j = -this.j
        this.k = -this.k
    }

    fun set(f: Float, g: Float, h: Float, i: Float) {
        this.i = f
        this.j = g
        this.k = h
        this.r = i
    }

    fun normalize() {
        val f = i() * i() + j() * j() + k() * k() + r() * r()

        if (f > 1.0E-6f) {
            val g = MathUtils.fastInvSqrt(f)
            this.i *= g
            this.j *= g
            this.k *= g
            this.r *= g
        } else {
            this.i = 0.0f
            this.j = 0.0f
            this.k = 0.0f
            this.r = 0.0f
        }
    }

    fun slerp(quaternion: Quaternion?, f: Float) {
        throw UnsupportedOperationException()
    }

    fun copy(): Quaternion {
        return Quaternion(this)
    }

    companion object {
        val ONE: Quaternion = Quaternion(0.0f, 0.0f, 0.0f, 1.0f)

        fun fromYXZ(f: Float, g: Float, h: Float): Quaternion {
            val quaternion: Quaternion = ONE.copy()
            quaternion.mul(Quaternion(0.0f, kotlin.math.sin((f / 2.0f).toDouble()).toFloat(), 0.0f, kotlin.math.cos((f / 2.0f).toDouble()).toFloat()))
            quaternion.mul(Quaternion(kotlin.math.sin((g / 2.0f).toDouble()).toFloat(), 0.0f, 0.0f, kotlin.math.cos((g / 2.0f).toDouble()).toFloat()))
            quaternion.mul(Quaternion(0.0f, 0.0f, kotlin.math.sin((h / 2.0f).toDouble()).toFloat(), kotlin.math.cos((h / 2.0f).toDouble()).toFloat()))
            return quaternion
        }

        fun fromXYZDegrees(vector3f: Vector3f): Quaternion {
            return fromXYZ(Math.toRadians(vector3f.x().toDouble()).toFloat(), Math.toRadians(vector3f.y().toDouble()).toFloat(),
                Math.toRadians(vector3f.z().toDouble()).toFloat())
        }

        fun fromXYZ(vector3f: Vector3f): Quaternion {
            return fromXYZ(vector3f.x(), vector3f.y(), vector3f.z())
        }

        fun fromXYZ(f: Float, g: Float, h: Float): Quaternion {
            val quaternion: Quaternion = ONE.copy()
            quaternion.mul(Quaternion(kotlin.math.sin((f / 2.0f).toDouble()).toFloat(), 0.0f, 0.0f, kotlin.math.cos((f / 2.0f).toDouble()).toFloat()))
            quaternion.mul(Quaternion(0.0f, kotlin.math.sin((g / 2.0f).toDouble()).toFloat(), 0.0f, kotlin.math.cos((g / 2.0f).toDouble()).toFloat()))
            quaternion.mul(Quaternion(0.0f, 0.0f, kotlin.math.sin((h / 2.0f).toDouble()).toFloat(), kotlin.math.cos((h / 2.0f).toDouble()).toFloat()))
            return quaternion
        }

        private fun cos(f: Float): Float {
            return kotlin.math.cos(f.toDouble()).toFloat()
        }

        private fun sin(f: Float): Float {
            return kotlin.math.sin(f.toDouble()).toFloat()
        }
    }
}