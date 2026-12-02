package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.easing.BackOutAnimation
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.gui.gamemenus.ShindoScreen
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.utils.MathUtils.interpolateFloat
import com.shindoclient.utils.Sound.Companion.play
import net.minecraft.client.gui.ScaledResolution
import java.awt.Color


@Suppress("SENSELESS_COMPARISON")
class SplashFade : ShindoScreen {

    private lateinit var iconAnimation: Animation
    private lateinit var fadeBackgroundAnimation: Animation
    var soundPlayed: Boolean = false

    constructor(manager: MenuManager) : super(manager, null)

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val instance: Shindo = Shindo.getInstance()
        val nvg: NanoVGManager = instance.getNanoVGManager()

        if (fadeBackgroundAnimation == null || !fadeBackgroundAnimation.isDone(Direction.FORWARDS)) {
            nvg.setupAndDraw(Runnable { drawNanoVG(nvg, sr) })
            if (!soundPlayed) {
                play("soar/audio/start.wav", true)
                soundPlayed = true
            }
        } else {
            instance.started = true
            setMenu(instance)
        }
    }

    private fun drawNanoVG(nvg: NanoVGManager, sr: ScaledResolution) {
        if (iconAnimation == null) {
            iconAnimation = BackOutAnimation(750, 1.0, 0.7f, Direction.FORWARDS)
            iconAnimation.reset()
        }

        if (iconAnimation != null) {
            if (iconAnimation.isDone(Direction.FORWARDS) && fadeBackgroundAnimation == null) {
                fadeBackgroundAnimation = DecelerateAnimation(400, 1.0, Direction.FORWARDS)
            }

            val progress = iconAnimation.getValue()
            val iconSize = interpolateFloat(130f, 18f, progress)
            val iconX = interpolateFloat(sr.scaledWidth / 2f, 19f, progress)
            val iconY = interpolateFloat(sr.scaledHeight / 2f, 17f, progress)

            nvg.drawRect(0f, 0f, sr.scaledWidth.toFloat(), sr.scaledHeight
                .toFloat(), Color(0, 0, 0, if (fadeBackgroundAnimation != null) (255 - (fadeBackgroundAnimation.getValue() * 255)).toInt() else 255))
            nvg.drawCenteredTextWithShadow(Shinconic.SHINDO, iconX, iconY, Color(255, 255, 255, 255).rgb, 5f, iconSize, Fonts.SHINCONIC) // size 130
        }
    }


}
