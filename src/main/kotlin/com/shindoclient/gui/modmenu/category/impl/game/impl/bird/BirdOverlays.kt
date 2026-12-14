package com.shindoclient.gui.modmenu.category.impl.game.impl.bird

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils.isInside
import java.awt.Color
import kotlin.math.max
import kotlin.math.min

class BirdOverlays {
	private val GOLD_COLOR = Color(255, 208, 46)
	private val HUD_SHADOW = Color(0, 0, 0, 140)
	private val OVERLAY_SCRIM = Color(0, 0, 0, 130)
	private val TITLE_SHADOW = Color(0, 0, 0, 170)
	private val TITLE_COLOR = Color(255, 72, 88)
	private val LABEL_SHADOW = Color(0, 0, 0, 110)
	private val LABEL_COLOR = Color(255, 255, 255, 210)

	private val TITLE_W = 140.0f
	private val TITLE_H = TITLE_W * (55.0f / 161.0f)
	private val CARD_W = 124.0f
	private val CARD_H = 74.0f
	private val STAR_W = 44.0f
	private val STAR_H = STAR_W * (238.0f / 246.0f)
	private val BTN_W = 58.0f
	private val BTN_H = 29.0f
	private val BTN_GAP = 8.0f
	private val DEATH_FLASH_MS = 180L

	private var startExitProgress = 0.0f
	private var playBtnX = 0f
	private var playBtnY: Float = 0f
	private var exitBtnX: Float = 0f
	private var exitBtnY: Float = 0f

	private var cachedPromptAlpha = 255
	private var cachedPromptColor: Color = Color.WHITE
	private var cachedPromptShadow = OVERLAY_SCRIM
	private var cachedFlashAlpha = -1
	private var cachedFlashColor: Color = Color.WHITE

	fun resetStartOverlay() {
		startExitProgress = 0.0f
	}

	fun updateStartOverlay(isStarted: Boolean, dt: Float) {
		if (isStarted && startExitProgress < 1.0f) {
			startExitProgress = min(1.0f, startExitProgress + dt * 2.8f)
		}
	}

	fun isStartVisible(): Boolean {
		return startExitProgress < 1.0f
	}

	fun renderHud(nvg: NanoVGManager, x: Int, y: Int, width: Int, score: Int, prevBest: Int) {
		val text = score.toString()
		nvg.drawCenteredText(text, x + (width * 0.5f) + 1.0f, y + 19.0f, HUD_SHADOW, 18.0f, Fonts.SEMIBOLD)
		nvg.drawCenteredText(text, x + (width * 0.5f), y + 18.0f, if (prevBest > 0 && score > prevBest) GOLD_COLOR else Color.WHITE, 18.0f, Fonts.SEMIBOLD)
	}

	fun renderStartOverlay(nvg: NanoVGManager, x: Int, y: Int, width: Int, height: Int, groundH: Float, skin: BirdSkin) {
		val cx = x + (width * 0.5f)
		val ease = startExitProgress * startExitProgress * startExitProgress

		nvg.drawImage(skin.title, cx - (TITLE_W * 0.5f), (y + 18.0f) - (TITLE_H + 36.0f) * ease, TITLE_W, TITLE_H)

		val promptY = (y + (height - groundH) - 16.0f) + (groundH + 28.0f) * ease
		val alpha = max(0, min(255, ((1.0f - startExitProgress) * 255.0f).toInt()))
		if (alpha != cachedPromptAlpha) {
			cachedPromptAlpha = alpha
			cachedPromptColor = Color(255, 255, 255, alpha)
			cachedPromptShadow = Color(0, 0, 0, min(130, (alpha * (130.0f / 255.0f)).toInt()))
		}
		nvg.drawCenteredText("Press SPACE or CLICK to start!", cx + 0.8f, promptY + 0.8f, cachedPromptShadow, 8.5f, Fonts.MEDIUM)
		nvg.drawCenteredText("Press SPACE or CLICK to start!", cx, promptY, cachedPromptColor, 8.5f, Fonts.MEDIUM)
	}

	fun renderDeathFlash(nvg: NanoVGManager, x: Int, y: Int, width: Int, height: Int, deathTime: Long) {
		val elapsed = System.currentTimeMillis() - deathTime
		if (elapsed < DEATH_FLASH_MS) {
			val alpha = ((1.0f - (elapsed / DEATH_FLASH_MS.toFloat())) * 120.0f).toInt()
			if (alpha != cachedFlashAlpha) {
				cachedFlashAlpha = alpha
				cachedFlashColor = Color(255, 255, 255, alpha)
			}
			nvg.drawRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), cachedFlashColor)
		}
	}

	fun renderDeathOverlay(nvg: NanoVGManager, x: Int, y: Int, width: Int, height: Int, groundH: Float, score: Int, bestScore: Int, isNewBest: Boolean, canRestart: Boolean, mouseX: Int, mouseY: Int, skin: BirdSkin) {
		nvg.drawRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), OVERLAY_SCRIM)

		val cx = x + (width * 0.5f)
		val cardX = cx - (CARD_W * 0.5f)
		val cardY = y + ((height - groundH) * 0.5f) - (CARD_H * 0.5f) + 2.0f

		nvg.drawCenteredText("Game Over", cx + 1.5f, (cardY - 18.0f) + 1.5f, TITLE_SHADOW, 24.0f, Fonts.BANGERS)
		nvg.drawCenteredText("Game Over", cx, cardY - 18.0f, TITLE_COLOR, 24.0f, Fonts.BANGERS)

		nvg.drawImage(skin.scoreCard, cardX, cardY, CARD_W, CARD_H)
		nvg.drawImage(if (isNewBest) skin.highScoreStar else skin.highScoreStarBlank, cardX + 34.0f - (STAR_W * 0.5f), cardY + ((CARD_H - STAR_H) * 0.5f), STAR_W, STAR_H)

		val rightX = cardX + 90.0f
		val bestStr = bestScore.toString()
		val scoreStr = score.toString()

		nvg.drawCenteredText("Best", rightX + 0.6f, cardY + 17.6f, LABEL_SHADOW, 8.0f, Fonts.MEDIUM)
		nvg.drawCenteredText("Best", rightX, cardY + 17.0f, LABEL_COLOR, 8.0f, Fonts.MEDIUM)
		nvg.drawCenteredText(bestStr, rightX + 0.8f, cardY + 29.8f, LABEL_SHADOW, 14.0f, Fonts.SEMIBOLD)
		nvg.drawCenteredText(bestStr, rightX, cardY + 29.0f, Color.WHITE, 14.0f, Fonts.SEMIBOLD)

		nvg.drawCenteredText("Score", rightX + 0.6f, cardY + 46.6f, LABEL_SHADOW, 8.0f, Fonts.MEDIUM)
		nvg.drawCenteredText("Score", rightX, cardY + 46.0f, LABEL_COLOR, 8.0f, Fonts.MEDIUM)
		nvg.drawCenteredText(scoreStr, rightX + 0.8f, cardY + 58.8f, LABEL_SHADOW, 14.0f, Fonts.SEMIBOLD)
		nvg.drawCenteredText(scoreStr, rightX, cardY + 58.0f, if (isNewBest) GOLD_COLOR else Color.WHITE, 14.0f, Fonts.SEMIBOLD)

		exitBtnX = cx - ((BTN_W * 2.0f + BTN_GAP) * 0.5f)
		exitBtnY = cardY + CARD_H + 10.0f
		playBtnX = exitBtnX + BTN_W + BTN_GAP
		playBtnY = exitBtnY

		nvg.drawImage(skin.exitButton, exitBtnX, exitBtnY + (if (isExitHovered(mouseX, mouseY)) -1.0f else 0.0f), BTN_W, BTN_H)
		nvg.drawImage(skin.playButton, playBtnX, playBtnY + (if (canRestart && isPlayHovered(mouseX, mouseY)) -1.0f else 0.0f), BTN_W, BTN_H)
	}

	fun isPlayHovered(mouseX: Int, mouseY: Int): Boolean {
		return isInside(mouseX, mouseY, playBtnX.toDouble(), playBtnY.toDouble(), BTN_W.toDouble(), BTN_H.toDouble())
	}

	fun isExitHovered(mouseX: Int, mouseY: Int): Boolean {
		return isInside(mouseX, mouseY, exitBtnX.toDouble(), exitBtnY.toDouble(), BTN_W.toDouble(), BTN_H.toDouble())
	}
}