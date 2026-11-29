package com.shindoclient.gui.modmenu.category.impl.game.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.color.AccentColor
import com.shindoclient.gui.modmenu.category.impl.GamesCategory
import com.shindoclient.gui.modmenu.category.impl.game.GameScene
import com.shindoclient.management.color.palette.ColorType
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.util.Random
import kotlin.math.max
import kotlin.math.min

class BirdScene(parent: GamesCategory?) : GameScene(parent, "Flappy Glide", "A terrible clone of the game Flappy Bird", LegacyIcon.PLAY) {
    // game stuff
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0
    private var score = 0
    private var gameStarted = false
    private var shouldStart = false
    private val gravity = 300f


    // pipe stuff
    private val pipeHoleHeight = 80
    private val pipeWidth = 30
    private var pipeOneX = 0f
    private var pipeTwoX = 0f
    private var pipeOneYGap = 0f
    private var pipeTwoYGap = 0f
    private var pipeSpeed = 0f

    // player stuff
    private val playerWidth = 15f
    private var playerTargetYPosition = 0f
    private var playerActualYPosition = 0f
    private var playerX = 0f
    private var inPipeOne = false
    private var inPipeTwo = false
    private var isPlayerDead = false

    var deathTime: Long = 0L

    override fun initGui() {
        x = this.getX()
        y = this.getY()
        width = this.getWidth()
        height = this.getHeight()
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        DeltaTime.Companion.getInstance().update() // bad practice
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val currentColor = colorManager.getCurrentColor()
        deltaTime = DeltaTime.Companion.getInstance().getDeltaTime()

        nvg.save()
        nvg.scissor(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())
        drawBackground(nvg, palette)
        if (gameStarted) {
            nvg.drawText(score.toString() + "", (x + 10).toFloat(), (y + 10).toFloat(), currentColor.getColor1(), 8f, Fonts.MEDIUM)
            drawPlayer(nvg, currentColor)
            drawPipes(nvg)
            if (!isPlayerDead) {
                detectCollisions()
            }
        } else {
            if (isPlayerDead) {
                nvg.drawCenteredText("You Died!", (x + (width / 2)).toFloat(), (y + (height / 2) - 14).toFloat(), Color(255, 31, 57), 15f, Fonts.SEMIBOLD)
                nvg.drawCenteredText("Your score is " + score, (x + (width / 2)).toFloat(), (y + (height / 2)).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
                if (System.currentTimeMillis() - deathTime >= 400) {
                    nvg.drawCenteredText("Press SPACE or CLICK to start!", (x + (width / 2)).toFloat(), (y + (height) - 16).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
                }
                if (shouldStart) {
                    startGame()
                }
            } else {
                nvg.drawCenteredText("Welcome to Bird!", (x + (width / 2)).toFloat(), (y + (height / 2) - 14).toFloat(), palette.getFontColor(ColorType.NORMAL), 15f, Fonts.SEMIBOLD)
                nvg.drawCenteredText("Press SPACE or CLICK to start!", (x + (width / 2)).toFloat(), (y + (height / 2)).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
                if (shouldStart) {
                    startGame()
                }
            }
        }
        nvg.restore()
        nvg.drawOutlineRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 10f, 8f, palette.getBackgroundColor(ColorType.NORMAL))
    }


    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        jump()
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        when (keyCode) {
            1 ->
                Keyboard.KEY_SPACE

                , Keyboard.KEY_UP, Keyboard.KEY_W, Keyboard.KEY_RETURN -> jump()
        }
    }

    val newPipeHeight: Float
        /*
	 * used to get the height of the top pipe for spawning it
	 */
        get() {
            val pipeRandomPercent: Float = (random.nextFloat() * 95 - ((pipeHoleHeight * 100f) / height))
            return max(10f, (pipeRandomPercent / 100) * height)
        }

    private fun die() {
        deathTime = System.currentTimeMillis()
        isPlayerDead = true
        gameStarted = false
    }

    private fun detectCollisions() {
        // if player hits pipe 1
        if (pipeOneX <= playerX + (playerWidth / 2) && pipeOneX + playerWidth >= playerX - (playerWidth / 2)) {
            if (y + playerActualYPosition - (playerWidth / 2) <= y + pipeOneYGap || y + playerActualYPosition + (playerWidth / 2) >= y + pipeOneYGap + pipeHoleHeight) {
                die()
            }
            inPipeOne = true
        } else if (inPipeOne) {
            score += 1
            inPipeOne = false
        }
        // if player hits pipe 2
        if (pipeTwoX <= playerX + (playerWidth / 2) && pipeTwoX + playerWidth >= playerX - (playerWidth / 2)) {
            if (y + playerActualYPosition - (playerWidth / 2) <= y + pipeTwoYGap || y + playerActualYPosition + (playerWidth / 2) >= y + pipeTwoYGap + pipeHoleHeight) {
                die()
            }
            inPipeTwo = true
        } else if (inPipeTwo) {
            score += 1
            inPipeTwo = false
        }
        // if player hits the ground
        if (playerActualYPosition > height - (playerWidth / 2)) {
            die()
        }
    }

    private fun jump() {
        if (!gameStarted) {
            if (isPlayerDead) {
                if (System.currentTimeMillis() - deathTime >= 400) {
                    shouldStart = true
                }
            } else {
                shouldStart = true
            }
        }
        playerTargetYPosition = playerTargetYPosition - (gravity / 3)
    }

    private fun drawPlayer(nvg: NanoVGManager, currentColor: AccentColor) {
        if (!isPlayerDead) {
            playerTargetYPosition = min((height - 5).toFloat(), playerTargetYPosition + (gravity * deltaTime))
            playerActualYPosition = GameScene.Companion.anim(playerActualYPosition, playerTargetYPosition, 10f, deltaTime)
        }
        nvg.drawGradientRoundedRect(playerX - (playerWidth / 2), y + playerActualYPosition - (playerWidth / 2), playerWidth, playerWidth, 3f, currentColor.getColor1(), currentColor.getColor2())
    }

    private fun drawPipes(nvg: NanoVGManager) {
        // new pipes
        if (pipeOneX < (x - pipeWidth)) {
            pipeOneX = (x + width + pipeWidth).toFloat()
            pipeOneYGap = this.newPipeHeight
        }
        if (pipeTwoX < (x - pipeWidth)) {
            pipeTwoX = (x + width + pipeWidth).toFloat()
            pipeTwoYGap = this.newPipeHeight
        }
        // move pipes
        if (!isPlayerDead) {
            pipeOneX = pipeOneX - (pipeSpeed * deltaTime)
            pipeTwoX = pipeTwoX - (pipeSpeed * deltaTime)
        }
        // draw xd
        nvg.drawRect(pipeOneX, y.toFloat(), pipeWidth.toFloat(), pipeOneYGap, Color(75, 255, 158))
        nvg.drawRect(pipeOneX, y + pipeOneYGap + pipeHoleHeight, pipeWidth.toFloat(), height - pipeOneYGap - pipeHoleHeight, Color(75, 255, 158))

        nvg.drawRect(pipeTwoX, y.toFloat(), pipeWidth.toFloat(), pipeTwoYGap, Color(75, 255, 158))
        nvg.drawRect(pipeTwoX, y + pipeTwoYGap + pipeHoleHeight, pipeWidth.toFloat(), height - pipeTwoYGap - pipeHoleHeight, Color(75, 255, 158))
    }

    private fun startGame() {
        pipeOneX = (x + width + pipeWidth).toFloat()
        pipeTwoX = (x + width + (width / 2) + pipeWidth).toFloat()
        pipeOneYGap = this.newPipeHeight
        pipeTwoYGap = this.newPipeHeight
        pipeSpeed = 100f
        score = 0
        playerX = (x + 40).toFloat()
        playerTargetYPosition = (height / 2).toFloat()
        playerActualYPosition = (height / 2).toFloat()
        inPipeOne = false
        inPipeTwo = false
        isPlayerDead = false
        shouldStart = false
        gameStarted = true
    }

    companion object {
        private var deltaTime = 0f

        private val random = Random()
    }
}
