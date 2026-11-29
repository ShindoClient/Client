package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.animation.normal.other.DecelerateAnimation
import com.shindoclient.utils.Sound
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.GlideScreen
import com.shindoclient.animation.normal.easing.BackOutAnimation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.utils.MathUtils
import java.awt.Color

class SplashFade(manager: MenuManager?) : GlideScreen(manager, null) {
    private var iconAnimation: Animation? = null
    private var fadeBackgroundAnimation: Animation? = null
    var soundPlayed: Boolean = false

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        if (fadeBackgroundAnimation == null || !fadeBackgroundAnimation!!.isDone(Direction.FORWARDS)) {
            nvg.setupAndDraw(Runnable { drawNanoVG(nvg, sr) })
            if (!soundPlayed) {
                Sound.Companion.play("shindo/audio/start.wav", true)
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
            iconAnimation!!.reset()
        }

        if (iconAnimation != null) {
            if (iconAnimation!!.isDone(Direction.FORWARDS) && fadeBackgroundAnimation == null) {
                fadeBackgroundAnimation = DecelerateAnimation(400, 1.0, Direction.FORWARDS)
            }

            val progress = iconAnimation!!.getValue()
            val iconSize = MathUtils.interpolateFloat(130f, 18f, progress)
            val iconX = MathUtils.interpolateFloat(sr.getScaledWidth() / 2f, 19f, progress)
            val iconY = MathUtils.interpolateFloat(sr.getScaledHeight() / 2f, 17f, progress)

            nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight()
                .toFloat(), Color(0, 0, 0, if (fadeBackgroundAnimation != null) (255 - (fadeBackgroundAnimation!!.getValue() * 255)).toInt() else 255))
            nvg.drawCenteredTextWithShadow(Icons.GLIDE, iconX, iconY, Color(255, 255, 255, 255).getRGB(), 5f, iconSize, Fonts.ICON_OUTLINE) // size 130
        }
    }
}
