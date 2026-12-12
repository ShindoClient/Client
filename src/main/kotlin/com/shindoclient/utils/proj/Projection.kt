package com.shindoclient.utils.proj

import net.minecraft.util.Vec3
import org.lwjgl.BufferUtils
import org.lwjgl.util.glu.GLU
import java.nio.FloatBuffer
import java.nio.IntBuffer

object Projection {
	@JvmStatic lateinit var MODELVIEW: FloatBuffer
	@JvmStatic lateinit var PROJECTION: FloatBuffer
	@JvmStatic lateinit var VIEWPORT: IntBuffer
	@JvmStatic var SCREEN_COORDS: FloatBuffer = BufferUtils.createFloatBuffer(3)

	@JvmStatic
	fun update(modelView: FloatBuffer, projection: FloatBuffer, viewport: IntBuffer) {
		MODELVIEW = modelView
		PROJECTION = projection
		VIEWPORT = viewport
	}

	@JvmStatic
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

		return Vec3(screenX.toDouble(), (VIEWPORT.get(3) - screenY).toDouble(), screenZ.toDouble())
	}
}
