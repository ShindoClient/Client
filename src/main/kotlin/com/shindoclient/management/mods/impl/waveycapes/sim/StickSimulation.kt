package com.shindoclient.management.mods.impl.waveycapes.sim

import com.shindoclient.management.mods.impl.WaveyCapesMod.Companion.getInstance
import com.shindoclient.utils.MathUtils.lerp
import com.shindoclient.utils.vector.Vector2
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin


object StickSimulation {
	@JvmField var points: MutableList<Point> = ArrayList()
	@JvmField var sticks: MutableList<Stick> = ArrayList()
	@JvmField var gravity: Float = 20f
	@JvmField var numIterations: Int = 30
	private const val maxBend = 5f

	fun simulate() {
		gravity = getInstance().getGravitySetting().getValueFloat()

		val deltaTime = 50f / 1000f

		val down = Vector2(0f, gravity * deltaTime)
		val tmp = Vector2(0f, 0f)
		for (p in points) {
			if (!p.locked) {
				tmp.copy(p.position)
				p.position.subtract(down)
				p.prevPosition.copy(tmp)
			}
		}

		val basePoint = points[0]
		for (p in points) {
			if (p !== basePoint && p.position.x - basePoint.position.x > 0) {
				p.position.x = basePoint.position.x - 0.1f
			}
		}

		for (i in points.size - 2 downTo 1) {
			var angle = getAngle(points[i].position, points[i - 1].position, points[i + 1].position)
			angle *= 57.2958
			if (angle > 360) {
				angle -= 360.0
			}
			if (angle < -360) {
				angle += 360.0
			}
			val abs = abs(angle)
			if (abs < 180 - maxBend) {
				val replacement = getReplacement(points[i].position, points[i - 1].position, angle, (180 - maxBend + 1).toDouble())
				points[i + 1].position = replacement
			}
			if (abs > 180 + maxBend) {
				val replacement = getReplacement(points[i].position, points[i - 1].position, angle, (180 + maxBend - 1).toDouble())
				points[i + 1].position = replacement
			}
		}

		for (i in 0..<numIterations) {
			for (x in sticks.indices.reversed()) {
				val stick = sticks[x]
				val stickCentre = stick.pointA.position.clone().add(stick.pointB.position).div(2f)
				val stickDir = stick.pointA.position.clone().subtract(stick.pointB.position).normalize()
				if (!stick.pointA.locked) {
					stick.pointA.position = stickCentre.clone().add(stickDir.clone().mul(stick.length / 2))
				}
				if (!stick.pointB.locked) {
					stick.pointB.position = stickCentre.clone().subtract(stickDir.clone().mul(stick.length / 2))
				}
			}
		}

		for (x in sticks.indices) {
			val stick = sticks[x]
			val stickDir = stick.pointA.position.clone().subtract(stick.pointB.position).normalize()
			if (!stick.pointB.locked) {
				stick.pointB.position = stick.pointA.position.clone().subtract(stickDir.mul(stick.length))
			}
		}
	}

	private fun getReplacement(middle: Vector2, prev: Vector2, angle: Double, target: Double): Vector2 {
		var theta = target / 57.2958
		val x = prev.x - middle.x
		val y = prev.y - middle.y
		if (angle < 0) {
			theta *= -1.0
		}
		val cs = cos(theta)
		val sn = sin(theta)
		return Vector2(((x * cs) - (y * sn) + middle.x).toFloat(), ((x * sn) + (y * cs) + middle.y).toFloat())
	}

	private fun getAngle(middle: Vector2, prev: Vector2, next: Vector2): Double {
		return atan2((next.y - middle.y).toDouble(), (next.x - middle.x).toDouble()) - atan2((prev.y - middle.y).toDouble(), (prev.x - middle.x).toDouble())
	}


	class Point {
		@JvmField var position: Vector2 = Vector2(0f, 0f)
		@JvmField var prevPosition: Vector2 = Vector2(0f, 0f)
		@JvmField var locked: Boolean = false

		fun getLerpX(delta: Float): Float {
			return lerp(delta, prevPosition.x, position.x)
		}

		fun getLerpY(delta: Float): Float {
			return lerp(delta, prevPosition.y, position.y)
		}
	}

	class Stick {
		@JvmField var pointA: Point
		@JvmField var pointB: Point
		@JvmField var length: Float

		constructor(pointA: Point, pointB: Point, length: Float) {
			this.pointA = pointA
			this.pointB = pointB
			this.length = length
		}
	}
}