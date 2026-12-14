package com.shindoclient.gui.modmenu.category.impl.game.impl.bird

import com.shindoclient.gui.modmenu.category.impl.game.GameScene

import com.shindoclient.management.nanovg.NanoVGManager
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class BirdPlayer {
	var posX: Float = 0f
	var posY: Float = 0f
	var motionY: Float = 0f
	var rotationPitch: Float = 0f
	private var flapTime = 0f
	private var bobPhase = 0f

	fun resetIdle(sceneX: Int, sceneW: Int, playableH: Float) {
		posX = sceneX + max(44.0f, sceneW * 0.22f)
		posY = playableH * 0.5f
		motionY = 0.0f
		rotationPitch = 0.0f
		flapTime = 0.0f
		bobPhase = 0.0f
	}

	fun resetStart(sceneX: Int, sceneW: Int, playableH: Float) {
		posX = sceneX + max(44.0f, sceneW * 0.22f)
		posY = playableH * 0.5f
		motionY = JUMP_VELOCITY
		rotationPitch = FLAP_TILT_RAD
		flapTime = 0.0f
	}

	fun flap() {
		motionY = JUMP_VELOCITY
	}

	fun updateIdle(sceneX: Int, sceneW: Int, playableH: Float, dt: Float) {
		bobPhase += dt * 4.5f
		flapTime += dt
		posX = sceneX + max(44.0f, sceneW * 0.22f)
		posY = playableH * 0.5f + sin(bobPhase.toDouble()).toFloat() * 5.0f
		rotationPitch = cos(bobPhase.toDouble()).toFloat() * 0.12f
	}

	fun onUpdate(playableH: Float, dt: Float): Boolean {
		motionY = min(MAX_FALL_SPEED, motionY + GRAVITY * dt)
		posY += motionY * dt
		flapTime += dt

		if (posY < HALF_SIZE) {
			posY = HALF_SIZE
			if (motionY < 0.0f) {
				motionY = 0.0f
			}
		}

		rotationPitch = GameScene.anim(rotationPitch, if (motionY < 0.0f) FLAP_TILT_RAD else Math.toRadians(-26.0 + min(1.0f, motionY / MAX_FALL_SPEED) * 96.0).toFloat(), 12.0f, dt)

		if (posY + HALF_SIZE - HITBOX_INSET >= playableH) {
			posY = playableH - HALF_SIZE + HITBOX_INSET
			return true
		}
		return false
	}

	fun renderBird(nvg: NanoVGManager, sceneY: Int, skin: BirdSkin) {
		val drawX = posX - HALF_SIZE
		val drawY = sceneY + posY - HALF_SIZE

		nvg.save()
		nvg.rotate(drawX + 2.0f, drawY + 2.5f, SIZE, SIZE, rotationPitch)
		nvg.drawImage(skin.birdShadow, drawX + 2.0f, drawY + 2.5f, SIZE, SIZE)
		nvg.restore()

		nvg.save()
		nvg.rotate(drawX, drawY, SIZE, SIZE, rotationPitch)
		nvg.drawImage(skin.getBirdFrame((flapTime * 10.0f).toInt())!!, drawX, drawY, SIZE, SIZE)
		nvg.restore()
	}

	val hitLeft: Float
		get() = posX - HALF_SIZE + HITBOX_INSET

	val hitRight: Float
		get() = posX + HALF_SIZE - HITBOX_INSET

	fun getHitTop(sceneY: Int): Float {
		return sceneY + posY - HALF_SIZE + HITBOX_INSET
	}

	fun getHitBottom(sceneY: Int): Float {
		return sceneY + posY + HALF_SIZE - HITBOX_INSET
	}

	companion object {
		private const val GRAVITY = 720.0f
		private val JUMP_VELOCITY = -220.0f
		private const val MAX_FALL_SPEED = 360.0f
		private const val SIZE = 18.0f
		private val HALF_SIZE = SIZE * 0.5f
		private const val HITBOX_INSET = 2.5f
		private val FLAP_TILT_RAD = Math.toRadians(-26.0).toFloat()
	}
}