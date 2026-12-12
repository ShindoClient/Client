package com.shindoclient.management.notification

import com.shindoclient.Shindo
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.TimerUtils
import com.shindoclient.utils.buffer.ScreenAlpha
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import java.awt.Color


class Notification {
	private lateinit var animation: Animation

	private val title: String
	private val message: String
	private val type: NotificationType
	private val timer: TimerUtils

	private val screenAlpha = ScreenAlpha()

	constructor(title: TranslateText, message: TranslateText, type: NotificationType) {
		this.title = title.getText()
		this.message = message.getText()
		this.type = type
		this.timer = TimerUtils()
	}

	constructor(title: String, message: String, type: NotificationType) {
		this.title = title
		this.message = message
		this.type = type
		this.timer = TimerUtils()
	}

	fun draw() {
		val nvg: NanoVGManager = Shindo.getInstance().getNanoVGManager()

		screenAlpha.wrap(Runnable { drawNanoVG(nvg) }, animation.valueFloat)
	}

	private fun drawNanoVG(nvg: NanoVGManager) {
		val sr = ScaledResolution(Minecraft.getMinecraft())
		val instance: Shindo = Shindo.getInstance()
		val currentColor = instance.getColorManager().getCurrentColor()

		var maxWidth: Float
		val titleWidth = nvg.getTextWidth(title, 9.6f, Fonts.MEDIUM)
		val messageWidth = nvg.getTextWidth(message, 7.6f, Fonts.REGULAR)

		if (titleWidth > messageWidth) {
			maxWidth = titleWidth
		} else {
			maxWidth = messageWidth
		}

		maxWidth += 31

		val x = (sr.scaledWidth - maxWidth).toInt() - 8
		val y = sr.scaledHeight - 29 - 8

		if (timer.delay(3000)) {
			animation.setDirection(Direction.BACKWARDS)
		}

		nvg.save()
		nvg.translate(160 - (animation.valueFloat * 160), 0f)

		nvg.drawShadow(x.toFloat(), y.toFloat(), maxWidth, 29f, 6f)
		nvg.drawGradientRoundedRect(x.toFloat(), y.toFloat(), maxWidth, 29f, 6f, ColorUtils.applyAlpha(currentColor.getColor1(), 220), ColorUtils.applyAlpha(currentColor.getColor2(), 220))
		nvg.drawText(type.getIcon(), (x + 5).toFloat(), y + 6f, Color.WHITE, 17f, Fonts.LUCIDE)
		nvg.drawText(title, (x + 26).toFloat(), y + 6f, Color.white, 9.6f, Fonts.MEDIUM)
		nvg.drawText(message, (x + 26).toFloat(), y + 17.5f, Color.WHITE, 7.5f, Fonts.REGULAR)

		nvg.restore()
	}

	fun show() {
		animation = EaseBackIn(300, 1.0, 0f)
		animation.setDirection(Direction.FORWARDS)
		animation.reset()
		timer.reset()
	}

	fun isShown(): Boolean {
		return !animation.isDone(Direction.BACKWARDS)
	}

	fun getAnimation(): Animation {
		return animation
	}

	fun getTimer(): TimerUtils {
		return timer
	}
}
