package com.shindoclient.management.mods.impl.skin3d

import net.minecraft.util.Vec3i
import org.lwjgl.util.vector.Vector3f

enum class SkinDirection {
	DOWN(Vec3i(0, -1, 0)), UP(Vec3i(0, 1, 0)), NORTH(Vec3i(0, 0, -1)), SOUTH(Vec3i(0, 0, 1)), WEST(Vec3i(-1, 0, 0)), EAST(Vec3i(1, 0, 0));

	constructor(normal: Vec3i) {
		this.normal = normal
	}

	private val normal: Vec3i

	fun getStepX(): Int {
		return this.normal.x
	}

	fun getStepY(): Int {
		return this.normal.y
	}

	fun getStepZ(): Int {
		return this.normal.z
	}

	fun step(): Vector3f {
		return Vector3f(getStepX().toFloat(), getStepY().toFloat(), getStepZ().toFloat())
	}
}
