package com.shindoclient.gui.modmenu.category.impl.game.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.management.color.AccentColor
import com.shindoclient.gui.modmenu.category.impl.GamesCategory
import com.shindoclient.gui.modmenu.category.impl.game.GameScene
import com.shindoclient.management.color.palette.ColorType
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.util.Random

class ClickyCatScene(parent: GamesCategory?) : GameScene(parent, "Clicky Cat", "Test your reaction time!", LegacyIcon.PLAY) {
    // I wrote this barely awake don't bully me too hard please -breadcat
    private val catImage = ResourceLocation("shindo/breadcat.png")

    // cat stuff
    private var catX = 0f
    private var catY = 0f
    private var rounds = 0
    private var currentRound = 0

    // score stuff
    private var lastAverage = 0f
    private var currentTimeStart: Long? = null
    private var currentTimeAverage = 0f

    // game logic stuff
    private var showTitle = true
    private var gameStarted = false
    private var gameFinished = false
    private var gameFinishedTime = 0L

    // display stuff
    private var progressBarProgress = 0f

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        DeltaTime.Companion.getInstance().update()
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()
        val currentColor = colorManager.getCurrentColor()
        deltaTime = DeltaTime.Companion.getInstance().getDeltaTime()

        nvg.save()
        nvg.scissor(getX().toFloat(), getY().toFloat(), getWidth().toFloat(), getHeight().toFloat())

        drawBackground(nvg, palette)
        if (gameStarted) {
            gameLogic(nvg, currentColor)
        } else {
            // menus
            if (showTitle) {
                nvg.drawCenteredText("Welcome to Clicky Cat!", getX() + (getWidth() / 2f), getY() + (getHeight() / 2f) - 12, palette.getFontColor(ColorType.NORMAL), 15f, Fonts.SEMIBOLD)
                nvg.drawCenteredText("CLICK to start!", getX() + (getWidth() / 2f), getY() + (getHeight() / 2f), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
            } else if (gameFinished) {
                nvg.drawCenteredText("Game Finished!", getX() + (getWidth() / 2f), getY() + (getHeight() / 2f) - 12, Color(255, 31, 57), 15f, Fonts.SEMIBOLD)
                nvg.drawCenteredText("Your average is " + (lastAverage).toInt() + " MS", getX() + (getWidth() / 2f), getY() + (getHeight() / 2f), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
                if ((System.currentTimeMillis() - gameFinishedTime) > 400) {
                    nvg.drawCenteredText("Click to play again!", getX() + (getWidth() / 2f), (getY() + (getHeight()) - 16).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
                }
            }
        }
        nvg.restore()
        // make the game rounded xd
        nvg.drawOutlineRoundedRect(getX().toFloat(), getY().toFloat(), getWidth().toFloat(), getHeight().toFloat(), 10f, 8f, palette.getBackgroundColor(ColorType.NORMAL))
    }

    private fun gameLogic(nvg: NanoVGManager, currentColor: AccentColor) {
        currentTimeAverage = (System.currentTimeMillis() - currentTimeStart!!).toFloat()
        progressBarProgress = GameScene.Companion.anim(progressBarProgress, (currentRound.toFloat() / rounds.toFloat()) * (getWidth() - 8f), 3f, deltaTime)
        nvg.drawRoundedRect((getX() + 4).toFloat(), (getY() + getHeight() - 6).toFloat(), progressBarProgress, 3f, 1.5f, currentColor.getColor1())
        drawCat(nvg, catX, catY)
        nvg.drawText(currentTimeAverage.toString() + " MS", (getX() + 10).toFloat(), (getY() + 10).toFloat(), currentColor.getColor1(), 8f, Fonts.MEDIUM)
        if (currentRound >= rounds) { // end of game
            progressBarProgress = 0f
            gameFinished = true
            gameStarted = false
            gameFinishedTime = System.currentTimeMillis()
        }
        if (catX < getX() || catX > (getX() + getWidth())) {
            catX = this.newCatX
        }
        if (catY < getY() || catY > (getY() + getHeight())) {
            catY = this.newCatY
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (gameStarted) {
            if (MouseUtils.isInside(mouseX, mouseY, catX.toDouble(), catY.toDouble(), 32.0, 32.0)) {
                // cat clicked
                catX = this.newCatX
                catY = this.newCatY
                lastAverage = (lastAverage + currentTimeAverage) / 2
                currentTimeStart = System.currentTimeMillis()
                currentRound += 1
            }
        } else {
            if ((System.currentTimeMillis() - gameFinishedTime) > 200 || showTitle) {
                // start the game
                showTitle = false
                gameStarted = true
                gameFinished = false
                gameFinishedTime = 0L
                startGame()
            }
        }
    }

    private fun startGame() {
        catX = this.newCatX
        catY = this.newCatY
        rounds = this.catQuantity
        currentRound = 0
        lastAverage = 0f
        currentTimeAverage = 0f
        currentTimeStart = System.currentTimeMillis()
    }

    val newCatX: Float
        get() = (getX() - 4) + (random.nextFloat() * ((getWidth() - 4) - 32))
    val newCatY: Float
        get() = (getY() - 4) + (random.nextFloat() * ((getHeight() - 6) - 32))

    val catQuantity: Int
        get() = (5 + (random.nextFloat() * 15)).toInt()

    private fun drawCat(nvg: NanoVGManager, x: Float, y: Float) {
        nvg.drawImage(catImage, x, y, 32f, 32f)
    }

    companion object {
        private var deltaTime = 0f

        private val random = Random()
    }
}
