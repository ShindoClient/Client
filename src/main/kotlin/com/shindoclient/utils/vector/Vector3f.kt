package com.shindoclient.utils.vector

import net.minecraft.util.MathHelper
import com.shindoclient.utils.MathUtils
import java.lang.Float.floatToIntBits

@Suppress("UNUSED")
class Vector3f {
    private var x = 0f

    private var y = 0f

    private var z = 0f

    constructor()

    constructor(f: Float, g: Float, h: Float) {
        this.x = f
        this.y = g
        this.z = h
    }

    constructor(vector4f: Vector4f) : this(vector4f.x(), vector4f.y(), vector4f.z())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        val vector3f = other as Vector3f
        if (vector3f.x.compareTo(this.x) != 0) return false
        if (vector3f.y.compareTo(this.y) != 0) return false
        return (vector3f.z.compareTo(this.z) == 0)
    }

    override fun hashCode(): Int {
        var i = floatToIntBits(this.x)
        i = 31 * i + floatToIntBits(this.y)
        i = 31 * i + floatToIntBits(this.z)
        return i
    }

    fun x(): Float {
        return this.x
    }

    fun y(): Float {
        return this.y
    }

    fun z(): Float {
        return this.z
    }

    fun mul(f: Float) {
        this.x *= f
        this.y *= f
        this.z *= f
    }

    fun mul(f: Float, g: Float, h: Float) {
        this.x *= f
        this.y *= g
        this.z *= h
    }

    fun clamp(vector3f: Vector3f, vector3f2: Vector3f) {
        this.x = MathHelper.clamp_float(this.x, vector3f.x(), vector3f2.x())
        this.y = MathHelper.clamp_float(this.y, vector3f.x(), vector3f2.y())
        this.z = MathHelper.clamp_float(this.z, vector3f.z(), vector3f2.z())
    }

    fun clamp(f: Float, g: Float) {
        this.x = MathHelper.clamp_float(this.x, f, g)
        this.y = MathHelper.clamp_float(this.y, f, g)
        this.z = MathHelper.clamp_float(this.z, f, g)
    }

    fun set(f: Float, g: Float, h: Float) {
        this.x = f
        this.y = g
        this.z = h
    }

    fun load(vector3f: Vector3f) {
        this.x = vector3f.x
        this.y = vector3f.y
        this.z = vector3f.z
    }

    fun add(f: Float, g: Float, h: Float) {
        this.x += f
        this.y += g
        this.z += h
    }

    fun add(vector3f: Vector3f) {
        this.x += vector3f.x
        this.y += vector3f.y
        this.z += vector3f.z
    }

    fun sub(vector3f: Vector3f) {
        this.x -= vector3f.x
        this.y -= vector3f.y
        this.z -= vector3f.z
    }

    fun dot(vector3f: Vector3f): Float {
        return this.x * vector3f.x + this.y * vector3f.y + this.z * vector3f.z
    }

    fun normalize(): Boolean {
        val f = this.x * this.x + this.y * this.y + this.z * this.z

        if (f < 1.0E-5) {
            return false
        }

        val g = MathUtils.fastInvSqrt(f)

        this.x *= g
        this.y *= g
        this.z *= g
        return true
    }

    fun cross(vector3f: Vector3f) {
        val f = this.x
        val g = this.y
        val h = this.z
        val i = vector3f.x()
        val j = vector3f.y()
        val k = vector3f.z()
        this.x = g * k - h * j
        this.y = h * i - f * k
        this.z = f * j - g * i
    }

    fun transform(quaternion: Quaternion) {
        val quaternion2 = Quaternion(quaternion)
        quaternion2.mul(Quaternion(x(), y(), z(), 0.0f))
        val quaternion3 = Quaternion(quaternion)
        quaternion3.conj()
        quaternion2.mul(quaternion3)
        set(quaternion2.i(), quaternion2.j(), quaternion2.k())
    }

    fun lerp(vector3f: Vector3f, f: Float) {
        val g = 1.0f - f
        this.x = this.x * g + vector3f.x * f
        this.y = this.y * g + vector3f.y * f
        this.z = this.z * g + vector3f.z * f
    }

    fun rotation(f: Float): Quaternion {
        return Quaternion(this, f, false)
    }

    fun rotationDegrees(f: Float): Quaternion {
        return Quaternion(this, f, true)
    }

    fun copy(): Vector3f {
        return Vector3f(this.x, this.y, this.z)
    }

    override fun toString(): String {
        return "[" + this.x + ", " + this.y + ", " + this.z + "]"
    }

    companion object {
        var XN: Vector3f = Vector3f(-1.0f, 0.0f, 0.0f)

        var XP: Vector3f = Vector3f(1.0f, 0.0f, 0.0f)

        var YN: Vector3f = Vector3f(0.0f, -1.0f, 0.0f)

        var YP: Vector3f = Vector3f(0.0f, 1.0f, 0.0f)

        var ZN: Vector3f = Vector3f(0.0f, 0.0f, -1.0f)

        var ZP: Vector3f = Vector3f(0.0f, 0.0f, 1.0f)

        var ZERO: Vector3f = Vector3f(0.0f, 0.0f, 0.0f)
    }
}