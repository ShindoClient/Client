package com.shindoclient.management.notification

import com.shindoclient.utils.TimerUtils
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.utils.buffer.ScreenAlpha
import com.shindoclient.animation.normal.Direction
import java.awt.Color

class Notification {
    var animation: Animation? = null
        private set
    private val title: String?
    private val message: String?
    private val type: NotificationType
    val timer: TimerUtils

    private val screenAlpha = ScreenAlpha()

    constructor(title: TranslateText, message: TranslateText, type: NotificationType) {
        this.title = title.getText()
        this.message = message.getText()
        this.type = type
        this.timer = TimerUtils()
    }

    constructor(title: String?, message: String?, type: NotificationType) {
        this.title = title
        this.message = message
        this.type = type
        this.timer = TimerUtils()
    }

    fun draw() {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        screenAlpha.wrap(Runnable { drawNanoVG(nvg) }, animation!!.getValueFloat())
    }

    private fun drawNanoVG(nvg: NanoVGManager) {
        val sr = ScaledResolution(Minecraft.getMinecraft())
        val instance: Shindo = Shindo.Companion.getInstance()
        val currentColor = instance.getColorManager().getCurrentColor()

        var maxWidth: Float
        val titleWidth = nvg.getTextWidth(title, 9.6f, Fonts.MEDIUM)
        val messageWidth = nvg.getTextWidth(message, 7.6f, Fonts.REGULAR)

        if (titleWidth > messageWidth) {
            maxWidth = titleWidth
        } else {
            maxWidth = messageWidth
        }

        maxWidth = maxWidth + 31

        val x = (sr.getScaledWidth() - maxWidth).toInt() - 8
        val y = sr.getScaledHeight() - 29 - 8

        if (timer.delay(3000)) {
            animation!!.setDirection(Direction.BACKWARDS)
        }

        nvg.save()
        nvg.translate(160 - (animation!!.getValueFloat() * 160), 0f)

        nvg.drawShadow(x.toFloat(), y.toFloat(), maxWidth, 29f, 6f)
        nvg.drawGradientRoundedRect(x.toFloat(), y.toFloat(), maxWidth, 29f, 6f, ColorUtils.applyAlpha(currentColor.getColor1(), 220), ColorUtils.applyAlpha(currentColor.getColor2(), 220))
        nvg.drawText(type.getIcon(), (x + 5).toFloat(), y + 6f, Color.WHITE, 17f, Fonts.LEGACYICON)
        nvg.drawText(title, (x + 26).toFloat(), y + 6f, Color.white, 9.6f, Fonts.MEDIUM)
        nvg.drawText(message, (x + 26).toFloat(), y + 17.5f, Color.WHITE, 7.5f, Fonts.REGULAR)

        nvg.restore()
    }

    fun show() {
        animation = EaseBackIn(300, 1.0, 0f)
        animation!!.setDirection(Direction.FORWARDS)
        animation!!.reset()
        timer.reset()
    }

    val isShown: Boolean
        get() = !animation!!.isDone(Direction.BACKWARDS)
}
