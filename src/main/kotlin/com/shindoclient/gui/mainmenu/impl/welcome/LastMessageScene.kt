package com.shindoclient.gui.mainmenu.impl.welcome

import com.shindoclient.utils.TimerUtils
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.utils.render.BlurUtils
import com.shindoclient.gui.mainmenu.impl.MainScene
import com.shindoclient.utils.Sound
import com.shindoclient.animation.normal.Direction
import java.awt.Color

class LastMessageScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private var fadeAnimation: Animation? = null
    private val blurAnimation: Animation
    private var step = 0
    private var message: String? = null
    private var soundPlayed = false

    private val timer = TimerUtils()

    init {
        blurAnimation = DecelerateAnimation(800, 13.0)
        blurAnimation.setValue(13.0)
    }


    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        val compMessage = "Setup is complete!"
        val welcomeMessage = "Thank you for choosing Glide Client!"

        BlurUtils.drawBlurScreen(1 + blurAnimation.getValueFloat())

        if (fadeAnimation == null && this.getParent().isDoneBackgroundAnimation()) {
            fadeAnimation = DecelerateAnimation(800, 1.0)
            fadeAnimation!!.setDirection(Direction.FORWARDS)
            fadeAnimation!!.reset()
            timer.reset()
        }

        if (blurAnimation.isDone(Direction.BACKWARDS)) {
            Shindo.Companion.getInstance().createFirstLoginFile()
            this.setCurrentScene(this.getSceneByClass(MainScene::class.java))
        }

        if (fadeAnimation != null) {
            when (step) {
                0 -> message = compMessage
                1 -> message = welcomeMessage
            }
            if (!soundPlayed) {
                Sound.Companion.play("shindo/audio/success.wav", true)
                soundPlayed = true
            }
            nvg.setupAndDraw(Runnable {
                nvg.drawCenteredText(message, (sr.getScaledWidth() / 2).toFloat(),
                    (sr.getScaledHeight() / 2) - (nvg.getTextHeight(message, 26f, Fonts.REGULAR) / 2),
                    Color(255, 255, 255, (fadeAnimation!!.getValueFloat() * 255).toInt()), 26f, Fonts.REGULAR)
            })

            if (timer.delay(3000) && fadeAnimation!!.getDirection() == Direction.FORWARDS) {
                fadeAnimation!!.setDirection(Direction.BACKWARDS)
                timer.reset()
            }

            if (fadeAnimation!!.isDone(Direction.BACKWARDS)) {
                if (step == 1) {
                    blurAnimation.setDirection(Direction.BACKWARDS)
                    return
                }

                step++
                fadeAnimation!!.setDirection(Direction.FORWARDS)
            }
        }
    }
}