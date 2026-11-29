package com.shindoclient.utils.proj

import net.minecraft.util.Vec3
import org.lwjgl.util.glu.GLU
import org.lwjgl.BufferUtils
import java.nio.FloatBuffer
import java.nio.IntBuffer

object Projection {
    lateinit var MODELVIEW: FloatBuffer
    lateinit var PROJECTION: FloatBuffer
    lateinit var VIEWPORT: IntBuffer
    var SCREEN_COORDS: FloatBuffer = BufferUtils.createFloatBuffer(3)

    @JvmStatic fun update(modelView: FloatBuffer, projection: FloatBuffer, viewport: IntBuffer) {
        MODELVIEW = modelView
        PROJECTION = projection
        VIEWPORT = viewport
    }

    fun w2s(x: Float, y: Float, z: Float): Vec3? {
        SCREEN_COORDS.clear()

        val valid = GLU.gluProject(x, y, z, MODELVIEW, PROJECTION, VIEWPORT, SCREEN_COORDS)

        if (!valid) return null

        val screenX = SCREEN_COORDS.get(0)
        val screenY = SCREEN_COORDS.get(1)
        val screenZ = SCREEN_COORDS.get(2)

        if (screenZ !in 0.0..1.0) {
            return null
        }

        return Vec3(screenX.toDouble(), (VIEWPORT!!.get(3) - screenY).toDouble(), screenZ.toDouble())
    }
}
