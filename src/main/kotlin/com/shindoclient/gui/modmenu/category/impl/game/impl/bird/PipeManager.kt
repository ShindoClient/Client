package com.shindoclient.gui.modmenu.category.impl.game.impl.bird

import com.shindoclient.management.nanovg.NanoVGManager
import java.util.*
import kotlin.math.max
import kotlin.math.min

class PipeManager {

	private val MAX_SPEED = 165.0f
	private val SPEED_PER_POINT = 2.2f

	private val PIPE_WIDTH = 30.0f
	private val PIPE_CAP_WIDTH = 34.0f
	private val PIPE_CAP_OVERHANG = (PIPE_CAP_WIDTH - PIPE_WIDTH) * 0.5f
	private val PIPE_CAP_HEIGHT = 12.0f
	private val PIPE_GAP_HEIGHT = 74.0f
	private val PIPE_SPACING = 150.0f
	private val PIPE_COUNT = 4

	private val rand = Random()


	class Pipe {
		var posX: Float = 0f
		var gapTop: Float = 0f
		var scored: Boolean = false
	}

	private val pipes: Array<Pipe?> = arrayOfNulls(PIPE_COUNT)
	var moveSpeed: Float = BASE_SPEED

	init {
		for (i in 0..<PIPE_COUNT) {
			pipes[i] = Pipe()
		}
	}

	fun reset(sceneX: Int, sceneW: Int, playableH: Float) {
		for (i in 0..<PIPE_COUNT) {
			pipes[i]!!.posX = (sceneX + sceneW + 40.0f) + i * PIPE_SPACING
			pipes[i]!!.gapTop = nextGapTop(playableH)
			pipes[i]!!.scored = false
		}
		moveSpeed = BASE_SPEED
	}

	fun onUpdate(sceneX: Int, sceneW: Int, playableH: Float, score: Int, dt: Float) {
		moveSpeed = min(MAX_SPEED, BASE_SPEED + score * SPEED_PER_POINT)

		var rightmostX = sceneX.toFloat()
		for (i in 0..<PIPE_COUNT) {
			if (pipes[i]!!.posX > rightmostX) {
				rightmostX = pipes[i]!!.posX
			}
		}

		for (i in 0..<PIPE_COUNT) {
			val pipe: Pipe? = pipes[i]
			pipe!!.posX -= moveSpeed * dt
			if (pipe.posX + PIPE_CAP_WIDTH < sceneX) {
				pipe.posX = max(rightmostX, (sceneX + sceneW).toFloat()) + PIPE_SPACING
				rightmostX = pipe.posX
				pipe.gapTop = nextGapTop(playableH)
				pipe.scored = false
			}
		}
	}

	fun collectPoints(player: BirdPlayer): Int {
		var gained = 0
		for (i in 0..<PIPE_COUNT) {
			if (!pipes[i]!!.scored && pipes[i]!!.posX + (PIPE_WIDTH * 0.5f) < player.posX) {
				pipes[i]!!.scored = true
				gained++
			}
		}
		return gained
	}

	fun checkCollision(player: BirdPlayer, sceneY: Int): Boolean {
		val hitLeft = player.hitLeft
		val hitRight = player.hitRight
		val hitTop = player.getHitTop(sceneY)
		val hitBottom = player.getHitBottom(sceneY)

		for (i in 0..<PIPE_COUNT) {
			val pipe: Pipe? = pipes[i]
			if (hitRight > pipe!!.posX && hitLeft < pipe.posX + PIPE_WIDTH) {
				if (hitTop < (sceneY + pipe.gapTop) || hitBottom > (sceneY + pipe.gapTop + PIPE_GAP_HEIGHT)) {
					return true
				}
			}
		}
		return false
	}

	fun renderPipes(nvg: NanoVGManager, sceneX: Int, sceneY: Int, sceneW: Int, playableBottom: Float, skin: BirdSkin) {
		for (i in 0..<PIPE_COUNT) {
			val pipe: Pipe? = pipes[i]
			if (pipe!!.posX + PIPE_CAP_WIDTH < sceneX || pipe.posX - 2.0f > sceneX + sceneW) {
				continue
			}

			val capX = pipe.posX - PIPE_CAP_OVERHANG

			if (pipe.gapTop > 0.0f) {
				if (pipe.gapTop > PIPE_CAP_HEIGHT) {
					nvg.drawImage(skin.pipeBody, pipe.posX, sceneY.toFloat(), PIPE_WIDTH, (pipe.gapTop - PIPE_CAP_HEIGHT) + 1.0f)
				}
				nvg.drawImage(skin.pipeCap, capX, sceneY + pipe.gapTop - PIPE_CAP_HEIGHT, PIPE_CAP_WIDTH, PIPE_CAP_HEIGHT)
			}

			val bottomY = sceneY + pipe.gapTop + PIPE_GAP_HEIGHT
			val bottomH = max(0.0f, playableBottom - bottomY)
			if (bottomH > 0.0f) {
				if (bottomH > PIPE_CAP_HEIGHT) {
					nvg.drawImage(skin.pipeBody, pipe.posX, (bottomY + PIPE_CAP_HEIGHT) - 1.0f, PIPE_WIDTH, (bottomH - PIPE_CAP_HEIGHT) + 1.0f)
				}
				nvg.drawImage(skin.pipeCap, capX, bottomY, PIPE_CAP_WIDTH, min(PIPE_CAP_HEIGHT, bottomH))
			}
		}
	}

	private fun nextGapTop(playableH: Float): Float {
		val margin = max(22.0f, PIPE_CAP_HEIGHT + 10.0f)
		return margin + rand.nextFloat() * max(0.0f, playableH - PIPE_GAP_HEIGHT - margin * 2.0f)
	}

	companion object {
		val BASE_SPEED: Float = 100.0f
	}
}