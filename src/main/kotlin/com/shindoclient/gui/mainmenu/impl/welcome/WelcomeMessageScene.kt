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
import com.shindoclient.animation.normal.Direction
import java.awt.Color

class WelcomeMessageScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    // Todo: translate text
    private var fadeAnimation: Animation? = null
    private var step = 0
    private var message: String? = null

    private val timer = TimerUtils()

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        val hello = "Hello!"
        val welcomeMessage = "Welcome to Shindo Client"
        val setupMessage = "An Updated Version of shindo Client"
        val setupMessage2 = "Time to setup Glide."

        BlurUtils.drawBlurScreen(14f)

        if (fadeAnimation == null && this.getParent().isDoneBackgroundAnimation()) {
            fadeAnimation = DecelerateAnimation(800, 1.0)
            fadeAnimation!!.setDirection(Direction.FORWARDS)
            fadeAnimation!!.reset()
            timer.reset()
        }

        if (fadeAnimation != null) {
            when (step) {
                0 -> message = hello
                1 -> message = welcomeMessage
                2 -> message = setupMessage
                3 -> message = setupMessage2
            }

            nvg.setupAndDraw(Runnable {
                nvg.drawCenteredText(message, (sr.getScaledWidth() / 2).toFloat(),
                    (sr.getScaledHeight() / 2) - (nvg.getTextHeight(message, 26f, Fonts.REGULAR) / 2),
                    Color(255, 255, 255, (fadeAnimation!!.getValueFloat() * 255).toInt()), 26f, Fonts.REGULAR)
            })

            if (timer.delay(2500) && fadeAnimation!!.getDirection() == Direction.FORWARDS) {
                fadeAnimation!!.setDirection(Direction.BACKWARDS)
                timer.reset()
            }

            if (fadeAnimation!!.isDone(Direction.BACKWARDS)) {
                if (step == 3) {
                    this.setCurrentScene(this.getSceneByClass(LanguageSelectScene::class.java))
                    return
                }

                step++
                fadeAnimation!!.setDirection(Direction.FORWARDS)
            }
        }
    }
}
