package com.shindoclient.utils.vector

import com.shindoclient.management.mods.impl.skin3d.SkinDirection
import org.lwjgl.util.vector.Vector3f

class Polygon(vertexs: Array<Vertex?>, f: Float, g: Float, h: Float, i: Float, j: Float, k: Float, bl: Boolean, dir: SkinDirection) {
    private val vertices: Array<Vertex?>
    private val normal: Vector3f

    init {
        this.vertices = vertexs
        val l = 0.0f / j
        val m = 0.0f / k
        vertexs[0] = vertexs[0]!!.remap(h / j - l, g / k + m)
        vertexs[1] = vertexs[1]!!.remap(f / j + l, g / k + m)
        vertexs[2] = vertexs[2]!!.remap(f / j + l, i / k - m)
        vertexs[3] = vertexs[3]!!.remap(h / j - l, i / k - m)

        if (bl) {
            val n = vertexs.size
            for (o in 0..<n / 2) {
                val vertex = vertexs[o]
                vertexs[o] = vertexs[n - 1 - o]
                vertexs[n - 1 - o] = vertex
            }
        }

        this.normal = dir.step()

        if (bl) {
            this.normal.setX(this.normal.getX() * -1)
        }
    }

    fun getVertices() = vertices
    fun getNormal() = normal
}
