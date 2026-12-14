package com.shindoclient.gui.modmenu.category.impl.game.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.dsl.drawImage
import com.shindoclient.gui.modmenu.category.impl.GamesCategory
import com.shindoclient.gui.modmenu.category.impl.game.GameScene
import com.shindoclient.gui.modmenu.category.impl.game.impl.bird.BirdOverlays
import com.shindoclient.gui.modmenu.category.impl.game.impl.bird.BirdPlayer
import com.shindoclient.gui.modmenu.category.impl.game.impl.bird.BirdSkin
import com.shindoclient.gui.modmenu.category.impl.game.impl.bird.PipeManager
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.util.*
import kotlin.math.max
import kotlin.math.min


class BirdScene(parent: GamesCategory): GameScene(parent, "Flappy Glide", "A terrible clone of the game Flappy Bird", Lucide.Play) {
	private val MAX_DELTA_TIME = 0.05f
	private val GROUND_HEIGHT = 16.0f
	private val GROUND_TILE_WIDTH = 64.0f
	private val RESTART_COOLDOWN_MS = 400L

	private val player: BirdPlayer = BirdPlayer()
	private val pipes: PipeManager = PipeManager()
	private val overlays: BirdOverlays = BirdOverlays()

	private var currentSkin: BirdSkin = BirdSkin.DEFAULT

	private var posX = 0
	private var posY: Int = 0
	private var width: Int = 0
	private var height: Int = 0
	private var score = 0
	private var bestScore: Int = 0
	private var prevBest: Int = 0
	private var isNewBest = false
	private var isStarted: Boolean = false
	private var isDead: Boolean = false
	private var deathTime: Long = 0
	private var lastFrameNanos: Long = 0
	private var groundOffset = 0f


	fun getSkin(): BirdSkin? {
		return currentSkin
	}

	fun setSkin(skin: BirdSkin?) {
		if (skin != null) {
			currentSkin = skin
		}
	}

	public override fun initGui() {
		updateBounds()
		lastFrameNanos = System.nanoTime()
		if (!isStarted && !isDead) {
			player.resetIdle(posX, width, height - GROUND_HEIGHT)
		}
	}

	private fun updateBounds() {
		posX = this.getX()
		posY = this.getY()
		width = this.getWidth()
		height = this.getHeight()
	}

	private fun nextDeltaTime(): Float {
		val now = System.nanoTime()
		if (lastFrameNanos == 0L) {
			lastFrameNanos = now
			return 0.0f
		}
		val dt = (now - lastFrameNanos) / 1000000000.0f
		lastFrameNanos = now
		return max(0.0f, min(dt, MAX_DELTA_TIME))
	}

	public override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		updateBounds()
		val dt = nextDeltaTime()

		val nvg = getInstance().getNanoVGManager()

		onUpdate(dt)

		nvg.save()
		nvg.scissor(posX.toFloat(), posY.toFloat(), width.toFloat(), height.toFloat())
		nvg.drawImage(currentSkin.background, posX, posY, width, height)

		if (isStarted || isDead) {
			pipes.renderPipes(nvg, posX, posY, width, posY + height - GROUND_HEIGHT, currentSkin)
			renderGround(nvg)
			player.renderBird(nvg, posY, currentSkin)
			if (isStarted) {
				overlays.renderHud(nvg, posX, posY, width, score, prevBest)
			}
		} else {
			renderGround(nvg)
			player.updateIdle(posX, width, height - GROUND_HEIGHT, dt)
			player.renderBird(nvg, posY, currentSkin)
		}

		if (isDead) {
			overlays.renderDeathFlash(nvg, posX, posY, width, height, deathTime)
			overlays.renderDeathOverlay(nvg, posX, posY, width, height, GROUND_HEIGHT, score, bestScore, isNewBest, (System.currentTimeMillis() - deathTime >= RESTART_COOLDOWN_MS), mouseX, mouseY, currentSkin)
		} else {
			overlays.updateStartOverlay(isStarted, dt)
			if (overlays.isStartVisible()) {
				overlays.renderStartOverlay(nvg, posX, posY, width, height, GROUND_HEIGHT, currentSkin)
			}
		}

		nvg.restore()
		nvg.drawOutlineRoundedRect(posX.toFloat(), posY.toFloat(), width.toFloat(), height.toFloat(), 10f, 8f, getInstance().getColorManager().getPalette().getBackgroundColor(ColorType.NORMAL))
	}

	private fun onUpdate(dt: Float) {
		if (!isStarted) {
			if (!isDead) {
				groundOffset = (groundOffset + PipeManager.BASE_SPEED * 0.5f * dt) % GROUND_TILE_WIDTH
			}
			return
		}

		val playableH = height - GROUND_HEIGHT
		pipes.onUpdate(posX, width, playableH, score, dt)
		groundOffset = (groundOffset + pipes.moveSpeed * dt) % GROUND_TILE_WIDTH

		if (player.onUpdate(playableH, dt)) {
			onDeath()
			return
		}

		val gained: Int = pipes.collectPoints(player)
		if (gained > 0) {
			score += gained
			if (score > bestScore) {
				bestScore = score
				isNewBest = true
			}
		}

		if (pipes.checkCollision(player, posY)) {
			onDeath()
		}
	}

	private fun renderGround(nvg: NanoVGManager) {
		var gx = posX - groundOffset
		while (gx < posX + width + GROUND_TILE_WIDTH) {
			nvg.drawImage(currentSkin.ground, gx, posY + height - GROUND_HEIGHT, GROUND_TILE_WIDTH, GROUND_HEIGHT)
			gx += GROUND_TILE_WIDTH
		}
	}

	public override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton != 0) {
			return
		}
		if (isDead) {
			if (overlays.isPlayHovered(mouseX, mouseY)) {
				onFlap()
			} else if (overlays.isExitHovered(mouseX, mouseY)) {
				isDead = false
				isStarted = false
				overlays.resetStartOverlay()
				getParent().exitCurrentScene()
			}
			return
		}
		if (isInside(mouseX, mouseY, posX.toDouble(), posY.toDouble(), width.toDouble(), height.toDouble())) {
			onFlap()
		}
	}

	public override fun keyTyped(typedChar: Char, keyCode: Int) {
		when (keyCode) {
			Keyboard.KEY_SPACE, Keyboard.KEY_UP, Keyboard.KEY_W, Keyboard.KEY_RETURN -> onFlap()
		}
	}

	private fun onDeath() {
		deathTime = System.currentTimeMillis()
		isDead = true
		isStarted = false
	}

	private fun onFlap() {
		if (!isStarted) {
			if (isDead && (System.currentTimeMillis() - deathTime < RESTART_COOLDOWN_MS)) {
				return
			}
			startGame()
		} else {
			player.flap()
		}
	}

	private fun startGame() {
		val playableH = max(120.0f, height - GROUND_HEIGHT)
		pipes.reset(posX, width, playableH)
		prevBest = bestScore
		score = 0
		isNewBest = false
		player.resetStart(posX, width, playableH)
		isDead = false
		isStarted = true
		lastFrameNanos = System.nanoTime()
	}
}
