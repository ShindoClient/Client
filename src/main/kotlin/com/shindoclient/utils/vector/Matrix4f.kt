package com.shindoclient.utils.vector


import java.lang.Float.floatToIntBits
import java.lang.StringBuilder
import java.nio.FloatBuffer
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.tan

@Suppress("UNUSED")
class Matrix4f {
    var m00: Float = 0f
    var m01: Float = 0f
    var m02: Float = 0f
    var m03: Float = 0f
    var m10: Float = 0f
    var m11: Float = 0f
    var m12: Float = 0f
    var m13: Float = 0f
    var m20: Float = 0f
    var m21: Float = 0f
    var m22: Float = 0f
    var m23: Float = 0f
    var m30: Float = 0f
    var m31: Float = 0f
    var m32: Float = 0f
    var m33: Float = 0f

    constructor()

    constructor(matrix4f: Matrix4f) {
        this.m00 = matrix4f.m00
        this.m01 = matrix4f.m01
        this.m02 = matrix4f.m02
        this.m03 = matrix4f.m03
        this.m10 = matrix4f.m10
        this.m11 = matrix4f.m11
        this.m12 = matrix4f.m12
        this.m13 = matrix4f.m13
        this.m20 = matrix4f.m20
        this.m21 = matrix4f.m21
        this.m22 = matrix4f.m22
        this.m23 = matrix4f.m23
        this.m30 = matrix4f.m30
        this.m31 = matrix4f.m31
        this.m32 = matrix4f.m32
        this.m33 = matrix4f.m33
    }

    constructor(quaternion: Quaternion) {
        val f = quaternion.i()
        val g = quaternion.j()
        val h = quaternion.k()
        val i = quaternion.r()
        val j = 2.0f * f * f
        val k = 2.0f * g * g
        val l = 2.0f * h * h
        this.m00 = 1.0f - k - l
        this.m11 = 1.0f - l - j
        this.m22 = 1.0f - j - k
        this.m33 = 1.0f
        val m = f * g
        val n = g * h
        val o = h * f
        val p = f * i
        val q = g * i
        val r = h * i
        this.m10 = 2.0f * (m + r)
        this.m01 = 2.0f * (m - r)
        this.m20 = 2.0f * (o - q)
        this.m02 = 2.0f * (o + q)
        this.m21 = 2.0f * (n + p)
        this.m12 = 2.0f * (n - p)
    }

    val isInteger: Boolean
        get() {
            val matrix4f = Matrix4f()
            matrix4f.m30 = 1.0f
            matrix4f.m31 = 1.0f
            matrix4f.m32 = 1.0f
            matrix4f.m33 = 0.0f
            val matrix4f2 = copy()
            matrix4f2.multiply(matrix4f)
            return (isInteger(matrix4f2.m00 / matrix4f2.m03) && isInteger(matrix4f2.m10 / matrix4f2.m13)
                    && isInteger(matrix4f2.m20 / matrix4f2.m23) && isInteger(matrix4f2.m01 / matrix4f2.m03)
                    && isInteger(matrix4f2.m11 / matrix4f2.m13) && isInteger(matrix4f2.m21 / matrix4f2.m23)
                    && isInteger(matrix4f2.m02 / matrix4f2.m03) && isInteger(matrix4f2.m12 / matrix4f2.m13)
                    && isInteger(matrix4f2.m22 / matrix4f2.m23))
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        val matrix4f = other as Matrix4f
        return (((matrix4f.m00.compareTo(this.m00) == 0) && (matrix4f.m01.compareTo(this.m01) == 0) && (matrix4f.m02.compareTo(this.m02) == 0) && (matrix4f.m03.compareTo(this.m03) == 0) && (matrix4f.m10.compareTo(this.m10) == 0) && (matrix4f.m11.compareTo(this.m11) == 0) && (matrix4f.m12.compareTo(this.m12) == 0) && (matrix4f.m13.compareTo(this.m13) == 0) && (matrix4f.m20.compareTo(this.m20) == 0) && (matrix4f.m21.compareTo(this.m21) == 0) && (matrix4f.m22.compareTo(this.m22) == 0) && (matrix4f.m23.compareTo(this.m23) == 0) && (matrix4f.m30.compareTo(this.m30) == 0) && (matrix4f.m31.compareTo(this.m31) == 0) && (matrix4f.m32.compareTo(this.m32) == 0) && (matrix4f.m33.compareTo(this.m33) == 0)))
    }

    override fun hashCode(): Int {
        var i = if (this.m00 != 0.0f) floatToIntBits(this.m00) else 0
        i = 31 * i + (if (this.m01 != 0.0f) floatToIntBits(this.m01) else 0)
        i = 31 * i + (if (this.m02 != 0.0f) floatToIntBits(this.m02) else 0)
        i = 31 * i + (if (this.m03 != 0.0f) floatToIntBits(this.m03) else 0)
        i = 31 * i + (if (this.m10 != 0.0f) floatToIntBits(this.m10) else 0)
        i = 31 * i + (if (this.m11 != 0.0f) floatToIntBits(this.m11) else 0)
        i = 31 * i + (if (this.m12 != 0.0f) floatToIntBits(this.m12) else 0)
        i = 31 * i + (if (this.m13 != 0.0f) floatToIntBits(this.m13) else 0)
        i = 31 * i + (if (this.m20 != 0.0f) floatToIntBits(this.m20) else 0)
        i = 31 * i + (if (this.m21 != 0.0f) floatToIntBits(this.m21) else 0)
        i = 31 * i + (if (this.m22 != 0.0f) floatToIntBits(this.m22) else 0)
        i = 31 * i + (if (this.m23 != 0.0f) floatToIntBits(this.m23) else 0)
        i = 31 * i + (if (this.m30 != 0.0f) floatToIntBits(this.m30) else 0)
        i = 31 * i + (if (this.m31 != 0.0f) floatToIntBits(this.m31) else 0)
        i = 31 * i + (if (this.m32 != 0.0f) floatToIntBits(this.m32) else 0)
        i = 31 * i + (if (this.m33 != 0.0f) floatToIntBits(this.m33) else 0)
        return i
    }

    fun load(floatBuffer: FloatBuffer) {
        this.m00 = floatBuffer.get(bufferIndex(0, 0))
        this.m01 = floatBuffer.get(bufferIndex(0, 1))
        this.m02 = floatBuffer.get(bufferIndex(0, 2))
        this.m03 = floatBuffer.get(bufferIndex(0, 3))
        this.m10 = floatBuffer.get(bufferIndex(1, 0))
        this.m11 = floatBuffer.get(bufferIndex(1, 1))
        this.m12 = floatBuffer.get(bufferIndex(1, 2))
        this.m13 = floatBuffer.get(bufferIndex(1, 3))
        this.m20 = floatBuffer.get(bufferIndex(2, 0))
        this.m21 = floatBuffer.get(bufferIndex(2, 1))
        this.m22 = floatBuffer.get(bufferIndex(2, 2))
        this.m23 = floatBuffer.get(bufferIndex(2, 3))
        this.m30 = floatBuffer.get(bufferIndex(3, 0))
        this.m31 = floatBuffer.get(bufferIndex(3, 1))
        this.m32 = floatBuffer.get(bufferIndex(3, 2))
        this.m33 = floatBuffer.get(bufferIndex(3, 3))
    }

    fun loadTransposed(floatBuffer: FloatBuffer) {
        this.m00 = floatBuffer.get(bufferIndex(0, 0))
        this.m01 = floatBuffer.get(bufferIndex(1, 0))
        this.m02 = floatBuffer.get(bufferIndex(2, 0))
        this.m03 = floatBuffer.get(bufferIndex(3, 0))
        this.m10 = floatBuffer.get(bufferIndex(0, 1))
        this.m11 = floatBuffer.get(bufferIndex(1, 1))
        this.m12 = floatBuffer.get(bufferIndex(2, 1))
        this.m13 = floatBuffer.get(bufferIndex(3, 1))
        this.m20 = floatBuffer.get(bufferIndex(0, 2))
        this.m21 = floatBuffer.get(bufferIndex(1, 2))
        this.m22 = floatBuffer.get(bufferIndex(2, 2))
        this.m23 = floatBuffer.get(bufferIndex(3, 2))
        this.m30 = floatBuffer.get(bufferIndex(0, 3))
        this.m31 = floatBuffer.get(bufferIndex(1, 3))
        this.m32 = floatBuffer.get(bufferIndex(2, 3))
        this.m33 = floatBuffer.get(bufferIndex(3, 3))
    }

    fun load(floatBuffer: FloatBuffer, bl: Boolean) {
        if (bl) {
            loadTransposed(floatBuffer)
        } else {
            load(floatBuffer)
        }
    }

    fun load(matrix4f: Matrix4f) {
        this.m00 = matrix4f.m00
        this.m01 = matrix4f.m01
        this.m02 = matrix4f.m02
        this.m03 = matrix4f.m03
        this.m10 = matrix4f.m10
        this.m11 = matrix4f.m11
        this.m12 = matrix4f.m12
        this.m13 = matrix4f.m13
        this.m20 = matrix4f.m20
        this.m21 = matrix4f.m21
        this.m22 = matrix4f.m22
        this.m23 = matrix4f.m23
        this.m30 = matrix4f.m30
        this.m31 = matrix4f.m31
        this.m32 = matrix4f.m32
        this.m33 = matrix4f.m33
    }

    override fun toString(): String {
        val stringBuilder = StringBuilder()
        stringBuilder.append("Matrix4f:\n")
        stringBuilder.append(this.m00)
        stringBuilder.append(" ")
        stringBuilder.append(this.m01)
        stringBuilder.append(" ")
        stringBuilder.append(this.m02)
        stringBuilder.append(" ")
        stringBuilder.append(this.m03)
        stringBuilder.append("\n")
        stringBuilder.append(this.m10)
        stringBuilder.append(" ")
        stringBuilder.append(this.m11)
        stringBuilder.append(" ")
        stringBuilder.append(this.m12)
        stringBuilder.append(" ")
        stringBuilder.append(this.m13)
        stringBuilder.append("\n")
        stringBuilder.append(this.m20)
        stringBuilder.append(" ")
        stringBuilder.append(this.m21)
        stringBuilder.append(" ")
        stringBuilder.append(this.m22)
        stringBuilder.append(" ")
        stringBuilder.append(this.m23)
        stringBuilder.append("\n")
        stringBuilder.append(this.m30)
        stringBuilder.append(" ")
        stringBuilder.append(this.m31)
        stringBuilder.append(" ")
        stringBuilder.append(this.m32)
        stringBuilder.append(" ")
        stringBuilder.append(this.m33)
        stringBuilder.append("\n")
        return stringBuilder.toString()
    }

    fun store(floatBuffer: FloatBuffer) {
        floatBuffer.put(bufferIndex(0, 0), this.m00)
        floatBuffer.put(bufferIndex(0, 1), this.m01)
        floatBuffer.put(bufferIndex(0, 2), this.m02)
        floatBuffer.put(bufferIndex(0, 3), this.m03)
        floatBuffer.put(bufferIndex(1, 0), this.m10)
        floatBuffer.put(bufferIndex(1, 1), this.m11)
        floatBuffer.put(bufferIndex(1, 2), this.m12)
        floatBuffer.put(bufferIndex(1, 3), this.m13)
        floatBuffer.put(bufferIndex(2, 0), this.m20)
        floatBuffer.put(bufferIndex(2, 1), this.m21)
        floatBuffer.put(bufferIndex(2, 2), this.m22)
        floatBuffer.put(bufferIndex(2, 3), this.m23)
        floatBuffer.put(bufferIndex(3, 0), this.m30)
        floatBuffer.put(bufferIndex(3, 1), this.m31)
        floatBuffer.put(bufferIndex(3, 2), this.m32)
        floatBuffer.put(bufferIndex(3, 3), this.m33)
    }

    fun storeTransposed(floatBuffer: FloatBuffer) {
        floatBuffer.put(bufferIndex(0, 0), this.m00)
        floatBuffer.put(bufferIndex(1, 0), this.m01)
        floatBuffer.put(bufferIndex(2, 0), this.m02)
        floatBuffer.put(bufferIndex(3, 0), this.m03)
        floatBuffer.put(bufferIndex(0, 1), this.m10)
        floatBuffer.put(bufferIndex(1, 1), this.m11)
        floatBuffer.put(bufferIndex(2, 1), this.m12)
        floatBuffer.put(bufferIndex(3, 1), this.m13)
        floatBuffer.put(bufferIndex(0, 2), this.m20)
        floatBuffer.put(bufferIndex(1, 2), this.m21)
        floatBuffer.put(bufferIndex(2, 2), this.m22)
        floatBuffer.put(bufferIndex(3, 2), this.m23)
        floatBuffer.put(bufferIndex(0, 3), this.m30)
        floatBuffer.put(bufferIndex(1, 3), this.m31)
        floatBuffer.put(bufferIndex(2, 3), this.m32)
        floatBuffer.put(bufferIndex(3, 3), this.m33)
    }

    fun store(floatBuffer: FloatBuffer, bl: Boolean) {
        if (bl) {
            storeTransposed(floatBuffer)
        } else {
            store(floatBuffer)
        }
    }

    fun setIdentity() {
        this.m00 = 1.0f
        this.m01 = 0.0f
        this.m02 = 0.0f
        this.m03 = 0.0f
        this.m10 = 0.0f
        this.m11 = 1.0f
        this.m12 = 0.0f
        this.m13 = 0.0f
        this.m20 = 0.0f
        this.m21 = 0.0f
        this.m22 = 1.0f
        this.m23 = 0.0f
        this.m30 = 0.0f
        this.m31 = 0.0f
        this.m32 = 0.0f
        this.m33 = 1.0f
    }

    fun adjugateAndDet(): Float {
        val f = this.m00 * this.m11 - this.m01 * this.m10
        val g = this.m00 * this.m12 - this.m02 * this.m10
        val h = this.m00 * this.m13 - this.m03 * this.m10
        val i = this.m01 * this.m12 - this.m02 * this.m11
        val j = this.m01 * this.m13 - this.m03 * this.m11
        val k = this.m02 * this.m13 - this.m03 * this.m12
        val l = this.m20 * this.m31 - this.m21 * this.m30
        val m = this.m20 * this.m32 - this.m22 * this.m30
        val n = this.m20 * this.m33 - this.m23 * this.m30
        val o = this.m21 * this.m32 - this.m22 * this.m31
        val p = this.m21 * this.m33 - this.m23 * this.m31
        val q = this.m22 * this.m33 - this.m23 * this.m32
        val r = this.m11 * q - this.m12 * p + this.m13 * o
        val s = -this.m10 * q + this.m12 * n - this.m13 * m
        val t = this.m10 * p - this.m11 * n + this.m13 * l
        val u = -this.m10 * o + this.m11 * m - this.m12 * l
        val v = -this.m01 * q + this.m02 * p - this.m03 * o
        val w = this.m00 * q - this.m02 * n + this.m03 * m
        val x = -this.m00 * p + this.m01 * n - this.m03 * l
        val y = this.m00 * o - this.m01 * m + this.m02 * l
        val z = this.m31 * k - this.m32 * j + this.m33 * i
        val aa = -this.m30 * k + this.m32 * h - this.m33 * g
        val ab = this.m30 * j - this.m31 * h + this.m33 * f
        val ac = -this.m30 * i + this.m31 * g - this.m32 * f
        val ad = -this.m21 * k + this.m22 * j - this.m23 * i
        val ae = this.m20 * k - this.m22 * h + this.m23 * g
        val af = -this.m20 * j + this.m21 * h - this.m23 * f
        val ag = this.m20 * i - this.m21 * g + this.m22 * f
        this.m00 = r
        this.m10 = s
        this.m20 = t
        this.m30 = u
        this.m01 = v
        this.m11 = w
        this.m21 = x
        this.m31 = y
        this.m02 = z
        this.m12 = aa
        this.m22 = ab
        this.m32 = ac
        this.m03 = ad
        this.m13 = ae
        this.m23 = af
        this.m33 = ag
        return f * q - g * p + h * o + i * n - j * m + k * l
    }

    fun determinant(): Float {
        val f = this.m00 * this.m11 - this.m01 * this.m10
        val g = this.m00 * this.m12 - this.m02 * this.m10
        val h = this.m00 * this.m13 - this.m03 * this.m10
        val i = this.m01 * this.m12 - this.m02 * this.m11
        val j = this.m01 * this.m13 - this.m03 * this.m11
        val k = this.m02 * this.m13 - this.m03 * this.m12
        val l = this.m20 * this.m31 - this.m21 * this.m30
        val m = this.m20 * this.m32 - this.m22 * this.m30
        val n = this.m20 * this.m33 - this.m23 * this.m30
        val o = this.m21 * this.m32 - this.m22 * this.m31
        val p = this.m21 * this.m33 - this.m23 * this.m31
        val q = this.m22 * this.m33 - this.m23 * this.m32
        return f * q - g * p + h * o + i * n - j * m + k * l
    }

    fun transpose() {
        var f = this.m10
        this.m10 = this.m01
        this.m01 = f
        f = this.m20
        this.m20 = this.m02
        this.m02 = f
        f = this.m21
        this.m21 = this.m12
        this.m12 = f
        f = this.m30
        this.m30 = this.m03
        this.m03 = f
        f = this.m31
        this.m31 = this.m13
        this.m13 = f
        f = this.m32
        this.m32 = this.m23
        this.m23 = f
    }

    fun invert(): Boolean {
        val f = adjugateAndDet()
        if (abs(f) > 1.0E-6f) {
            multiply(f)
            return true
        }
        return false
    }

    fun multiply(matrix4f: Matrix4f) {
        val f = this.m00 * matrix4f.m00 + this.m01 * matrix4f.m10 + this.m02 * matrix4f.m20 + this.m03 * matrix4f.m30
        val g = this.m00 * matrix4f.m01 + this.m01 * matrix4f.m11 + this.m02 * matrix4f.m21 + this.m03 * matrix4f.m31
        val h = this.m00 * matrix4f.m02 + this.m01 * matrix4f.m12 + this.m02 * matrix4f.m22 + this.m03 * matrix4f.m32
        val i = this.m00 * matrix4f.m03 + this.m01 * matrix4f.m13 + this.m02 * matrix4f.m23 + this.m03 * matrix4f.m33
        val j = this.m10 * matrix4f.m00 + this.m11 * matrix4f.m10 + this.m12 * matrix4f.m20 + this.m13 * matrix4f.m30
        val k = this.m10 * matrix4f.m01 + this.m11 * matrix4f.m11 + this.m12 * matrix4f.m21 + this.m13 * matrix4f.m31
        val l = this.m10 * matrix4f.m02 + this.m11 * matrix4f.m12 + this.m12 * matrix4f.m22 + this.m13 * matrix4f.m32
        val m = this.m10 * matrix4f.m03 + this.m11 * matrix4f.m13 + this.m12 * matrix4f.m23 + this.m13 * matrix4f.m33
        val n = this.m20 * matrix4f.m00 + this.m21 * matrix4f.m10 + this.m22 * matrix4f.m20 + this.m23 * matrix4f.m30
        val o = this.m20 * matrix4f.m01 + this.m21 * matrix4f.m11 + this.m22 * matrix4f.m21 + this.m23 * matrix4f.m31
        val p = this.m20 * matrix4f.m02 + this.m21 * matrix4f.m12 + this.m22 * matrix4f.m22 + this.m23 * matrix4f.m32
        val q = this.m20 * matrix4f.m03 + this.m21 * matrix4f.m13 + this.m22 * matrix4f.m23 + this.m23 * matrix4f.m33
        val r = this.m30 * matrix4f.m00 + this.m31 * matrix4f.m10 + this.m32 * matrix4f.m20 + this.m33 * matrix4f.m30
        val s = this.m30 * matrix4f.m01 + this.m31 * matrix4f.m11 + this.m32 * matrix4f.m21 + this.m33 * matrix4f.m31
        val t = this.m30 * matrix4f.m02 + this.m31 * matrix4f.m12 + this.m32 * matrix4f.m22 + this.m33 * matrix4f.m32
        val u = this.m30 * matrix4f.m03 + this.m31 * matrix4f.m13 + this.m32 * matrix4f.m23 + this.m33 * matrix4f.m33
        this.m00 = f
        this.m01 = g
        this.m02 = h
        this.m03 = i
        this.m10 = j
        this.m11 = k
        this.m12 = l
        this.m13 = m
        this.m20 = n
        this.m21 = o
        this.m22 = p
        this.m23 = q
        this.m30 = r
        this.m31 = s
        this.m32 = t
        this.m33 = u
    }

    fun multiply(quaternion: Quaternion) {
        multiply(Matrix4f(quaternion))
    }

    fun multiply(f: Float) {
        this.m00 *= f
        this.m01 *= f
        this.m02 *= f
        this.m03 *= f
        this.m10 *= f
        this.m11 *= f
        this.m12 *= f
        this.m13 *= f
        this.m20 *= f
        this.m21 *= f
        this.m22 *= f
        this.m23 *= f
        this.m30 *= f
        this.m31 *= f
        this.m32 *= f
        this.m33 *= f
    }

    fun add(matrix4f: Matrix4f) {
        this.m00 += matrix4f.m00
        this.m01 += matrix4f.m01
        this.m02 += matrix4f.m02
        this.m03 += matrix4f.m03
        this.m10 += matrix4f.m10
        this.m11 += matrix4f.m11
        this.m12 += matrix4f.m12
        this.m13 += matrix4f.m13
        this.m20 += matrix4f.m20
        this.m21 += matrix4f.m21
        this.m22 += matrix4f.m22
        this.m23 += matrix4f.m23
        this.m30 += matrix4f.m30
        this.m31 += matrix4f.m31
        this.m32 += matrix4f.m32
        this.m33 += matrix4f.m33
    }

    fun subtract(matrix4f: Matrix4f) {
        this.m00 -= matrix4f.m00
        this.m01 -= matrix4f.m01
        this.m02 -= matrix4f.m02
        this.m03 -= matrix4f.m03
        this.m10 -= matrix4f.m10
        this.m11 -= matrix4f.m11
        this.m12 -= matrix4f.m12
        this.m13 -= matrix4f.m13
        this.m20 -= matrix4f.m20
        this.m21 -= matrix4f.m21
        this.m22 -= matrix4f.m22
        this.m23 -= matrix4f.m23
        this.m30 -= matrix4f.m30
        this.m31 -= matrix4f.m31
        this.m32 -= matrix4f.m32
        this.m33 -= matrix4f.m33
    }

    fun trace(): Float {
        return this.m00 + this.m11 + this.m22 + this.m33
    }

    fun translate(vector3f: Vector3f) {
        this.m03 += vector3f.x()
        this.m13 += vector3f.y()
        this.m23 += vector3f.z()
    }

    fun copy(): Matrix4f {
        return Matrix4f(this)
    }

    fun multiplyWithTranslation(f: Float, g: Float, h: Float) {
        this.m03 += this.m00 * f + this.m01 * g + this.m02 * h
        this.m13 += this.m10 * f + this.m11 * g + this.m12 * h
        this.m23 += this.m20 * f + this.m21 * g + this.m22 * h
        this.m33 += this.m30 * f + this.m31 * g + this.m32 * h
    }

    companion object {
        private fun isInteger(f: Float): Boolean {
            return (abs(f - f.roundToInt()) <= 1.0E-5)
        }

        private fun bufferIndex(i: Int, j: Int): Int {
            return j * 4 + i
        }

        fun perspective(d: Double, f: Float, g: Float, h: Float): Matrix4f {
            val i = (1.0 / tan(d * 0.01745329238474369 / 2.0)).toFloat()
            val matrix4f = Matrix4f()
            matrix4f.m00 = i / f
            matrix4f.m11 = i
            matrix4f.m22 = (h + g) / (g - h)
            matrix4f.m32 = -1.0f
            matrix4f.m23 = 2.0f * h * g / (g - h)
            return matrix4f
        }

        fun orthographic(f: Float, g: Float, h: Float, i: Float): Matrix4f {
            val matrix4f = Matrix4f()
            matrix4f.m00 = 2.0f / f
            matrix4f.m11 = 2.0f / g
            val j = i - h
            matrix4f.m22 = -2.0f / j
            matrix4f.m33 = 1.0f
            matrix4f.m03 = -1.0f
            matrix4f.m13 = 1.0f
            matrix4f.m23 = -(i + h) / j
            return matrix4f
        }

        fun orthographic(f: Float, g: Float, h: Float, i: Float, j: Float, k: Float): Matrix4f {
            val matrix4f = Matrix4f()
            val l = g - f
            val m = h - i
            val n = k - j
            matrix4f.m00 = 2.0f / l
            matrix4f.m11 = 2.0f / m
            matrix4f.m22 = -2.0f / n
            matrix4f.m03 = -(g + f) / l
            matrix4f.m13 = -(h + i) / m
            matrix4f.m23 = -(k + j) / n
            matrix4f.m33 = 1.0f
            return matrix4f
        }

        fun createScaleMatrix(f: Float, g: Float, h: Float): Matrix4f {
            val matrix4f = Matrix4f()
            matrix4f.m00 = f
            matrix4f.m11 = g
            matrix4f.m22 = h
            matrix4f.m33 = 1.0f
            return matrix4f
        }

        fun createTranslateMatrix(f: Float, g: Float, h: Float): Matrix4f {
            val matrix4f = Matrix4f()
            matrix4f.m00 = 1.0f
            matrix4f.m11 = 1.0f
            matrix4f.m22 = 1.0f
            matrix4f.m33 = 1.0f
            matrix4f.m03 = f
            matrix4f.m13 = g
            matrix4f.m23 = h
            return matrix4f
        }
    }
}