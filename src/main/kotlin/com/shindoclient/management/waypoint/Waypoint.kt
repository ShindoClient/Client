package com.shindoclient.management.waypoint

import java.awt.Color

class Waypoint {
	private val world: String
	private val name: String
	private val x: Double
	private val y: Double
	private val z: Double
	private val color: Color

	constructor(world: String, name: String, x: Double, y: Double, z: Double, color: Color) {
		this.world = world
		this.name = name
		this.x = x
		this.y = y
		this.z = z
		this.color = color
	}

	fun getWorld(): String {
		return world
	}

	fun getName(): String {
		return name
	}

	fun getX(): Double {
		return x
	}

	fun getY(): Double {
		return y
	}

	fun getZ(): Double {
		return z
	}

	fun getColor(): Color {
		return color
	}
}
