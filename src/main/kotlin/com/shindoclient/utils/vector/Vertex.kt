package com.shindoclient.utils.vector

import org.lwjgl.util.vector.Vector3f

@Suppress("UNUSED")
class Vertex(private val pos: Vector3f?, private val u: Float, private val v: Float) {
    constructor(f: Float, g: Float, h: Float, i: Float, j: Float) : this(Vector3f(f, g, h), i, j)

    fun remap(f: Float, g: Float): Vertex {
        return Vertex(this.pos, f, g)
    }

    fun getPos() = pos
    fun getU() = u
    fun getV() = v
}
