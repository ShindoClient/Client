package com.shindoclient.management.notification

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.types.Size
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.TimerUtils
import com.shindoclient.utils.buffer.ScreenAlpha
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.ResourceLocation
import org.lwjgl.input.Mouse
import java.awt.Color
import java.io.File
import kotlin.math.max
import kotlin.math.min


class Notification {
	private var animation: Animation? = null

	private val title: String
	private val message: String
	private val type: NotificationType
	private val timer: TimerUtils

	private val thumbnail: File?
	private val iconImage: ResourceLocation?
	private var buttons: MutableList<NotificationButton?>

	private var cardX = 0f
	private var cardY: Float = 0f
	private var cardWidth: Float = 0f
	private var cardHeight: Float = 0f
	private var buttonsVisible = false
	private val bannerImageSize = Size(0f, 0f)
	private var bannerSizeLoaded = false
	private var cachedBannerHeight = 0.0f

	private val yOffsetAnimation = SimpleAnimation(0.0f)
	private var yOffsetInitialized = false
	private val buttonExpandAnimation = SimpleAnimation(0.0f)

	constructor(title: TranslateText, message: TranslateText, type: NotificationType): this(title.getText(), message.getText(), type, null, null, mutableListOf<NotificationButton?>())

	constructor(title: String, message: String, type: NotificationType): this(title, message, type, null, null, mutableListOf<NotificationButton?>())

	constructor(title: String, message: String, type: NotificationType, buttons: MutableList<NotificationButton?>): this(title, message, type, null, null, buttons)

	constructor(title: String, message: String, iconImage: ResourceLocation?): this(title, message, NotificationType.INFO, null, iconImage, mutableListOf<NotificationButton?>())

	constructor(title: String, message: String, type: NotificationType, thumbnail: File?, buttons: MutableList<NotificationButton?>): this(title, message, type, thumbnail, null, buttons)

	constructor(title: String, message: String, type: NotificationType, thumbnail: File?, iconImage: ResourceLocation?, buttons: MutableList<NotificationButton?>) {
		this.title = title
		this.message = message
		this.type = type
		this.thumbnail = thumbnail
		this.iconImage = iconImage
		this.buttons = buttons
		this.timer = TimerUtils()
	}

	private fun shouldShowButtons(): Boolean {
		return buttons.isNotEmpty() && NotificationManager.isClickableGui(Minecraft.getMinecraft().currentScreen)
	}

	fun draw(screenAlpha: ScreenAlpha, targetOffsetY: Float) {
		if (!yOffsetInitialized) {
			yOffsetAnimation.value = targetOffsetY
			yOffsetInitialized = true
		} else {
			yOffsetAnimation.setAnimation(targetOffsetY, 16.0)
		}

		buttonExpandAnimation.setAnimation(if (shouldShowButtons()) 1.0f else 0.0f, 16.0)

		val offsetY = yOffsetAnimation.value
		val nvg = getInstance().getNanoVGManager()
		screenAlpha.wrap(Runnable { drawNanoVG(nvg, offsetY) }, animation!!.valueFloat)
	}

	fun getHeight(): Float {
		val expand = buttonExpandAnimation.value

		if (thumbnail != null) {
			val padding = 5.0f
			val thumbWidth = 148.0f - (padding * 2.0f)
			val thumbHeight = thumbWidth * 9.0f / 16.0f
			val footerHeight = expand * (4.0f + 16.0f)
			return padding + thumbHeight + footerHeight + padding
		}

		if (iconImage != null) {
			if (cachedBannerHeight > 0.0f) {
				return cachedBannerHeight
			}
			val nvg = getInstance().getNanoVGManager()
			return computeBannerHeight(nvg, expand)
		}

		return 29.0f + expand * (16.0f + 6.0f)
	}

	private fun getBannerImageHeight(nvg: NanoVGManager?, imageWidth: Float): Float {
		if (!bannerSizeLoaded && nvg != null) {
			nvg.getImageSize(iconImage, bannerImageSize)
			if (bannerImageSize.width > 0 && bannerImageSize.height > 0) {
				bannerSizeLoaded = true
			}
		}
		if (bannerImageSize.width > 0 && bannerImageSize.height > 0) {
			return imageWidth * (bannerImageSize.height / bannerImageSize.width)
		}
		return imageWidth * 9.0f / 16.0f
	}

	private fun computeBannerHeight(nvg: NanoVGManager?, expand: Float): Float {
		val padding = 5.0f
		val width = 148.0f
		val imageWidth = width - (padding * 2.0f)
		val imageHeight = getBannerImageHeight(nvg, imageWidth)

		var contentHeight = padding + imageHeight
		val hasTitle = title.isNotEmpty()
		val hasMessage = message.isNotEmpty()

		if (hasTitle) {
			contentHeight += 5.0f + 11.0f
		}
		if (hasMessage) {
			contentHeight += (if (hasTitle) 2.0f else 5.0f)
			val msgHeight = nvg?.getTextBoxHeight(message, 7.6f, Fonts.REGULAR, imageWidth) ?: 10.0f
			contentHeight += max(9.0f, msgHeight)
		}
		if (buttons.isNotEmpty()) {
			contentHeight += expand * (4.0f + 16.0f)
		}
		return contentHeight + padding
	}

	private fun drawNanoVG(nvg: NanoVGManager, offsetY: Float) {
		val mc = Minecraft.getMinecraft()
		val sr = ScaledResolution(mc)
		val instance = getInstance()
		val currentColor = instance.getColorManager().getCurrentColor()

		val guiOpen: Boolean = NotificationManager.isClickableGui(mc.currentScreen)
		var mouseX = -1
		var mouseY = -1
		if (guiOpen && mc.displayWidth > 0 && mc.displayHeight > 0) {
			mouseX = Mouse.getX() * sr.scaledWidth / mc.displayWidth
			mouseY = sr.scaledHeight - Mouse.getY() * sr.scaledHeight / mc.displayHeight - 1
		}

		buttonsVisible = guiOpen && buttons.isNotEmpty()
		val expand = buttonExpandAnimation.value

		if (thumbnail != null) {
			drawThumbnailNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY)
		} else if (iconImage != null) {
			drawBannerNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY)
		} else {
			drawStandardNotification(nvg, sr, currentColor, offsetY, expand, mouseX, mouseY)
		}

		val hovering = guiOpen && mouseX >= cardX && mouseX <= cardX + cardWidth && mouseY >= cardY && mouseY <= cardY + cardHeight

		if (hovering && animation?.getDirection() == Direction.FORWARDS) {
			timer.reset()
		} else if (timer.delay(3000)) {
			animation?.setDirection(Direction.BACKWARDS)
		}
	}

	private fun drawThumbnailNotification(nvg: NanoVGManager, sr: ScaledResolution, currentColor: AccentColor, offsetY: Float, expand: Float, mouseX: Int, mouseY: Int) {
		val padding = 5.0f
		val outerRadius = 9.0f
		val innerRadius = outerRadius - padding
		val width = 148.0f
		val thumbWidth = width - (padding * 2.0f)
		val thumbHeight = thumbWidth * 9.0f / 16.0f
		val buttonHeight = 16.0f
		val footerHeight = expand * (4.0f + buttonHeight)
		val height = padding + thumbHeight + footerHeight + padding

		val x = sr.scaledWidth - width - 8.0f
		val y = sr.scaledHeight - height - 8.0f - offsetY
		val slideOffset = (width + 16.0f) * (1.0f - animation!!.valueFloat)

		this.cardX = x + slideOffset
		this.cardY = y
		this.cardWidth = width
		this.cardHeight = height

		nvg.save()
		nvg.translate(slideOffset, 0f)

		nvg.drawShadow(x, y, width, height, outerRadius)
		nvg.drawGradientRoundedRect(x, y, width, height, outerRadius, applyAlpha(currentColor.getColor1(), 220), applyAlpha(currentColor.getColor2(), 220))

		nvg.drawRoundedImage(thumbnail!!, x + padding, y + padding, thumbWidth, thumbHeight, innerRadius)

		if (expand > 0.02f && buttons.isNotEmpty()) {
			nvg.save()
			nvg.scissor(x, y, width, height)
			val btnY = y + padding + thumbHeight + 4.0f - ((1.0f - expand) * 4.0f)
			drawButtons(nvg, x + padding, btnY, thumbWidth, buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY)
			nvg.restore()
		}

		nvg.restore()
	}

	private fun drawBannerNotification(nvg: NanoVGManager, sr: ScaledResolution, currentColor: AccentColor, offsetY: Float, expand: Float, mouseX: Int, mouseY: Int) {
		val padding = 5.0f
		val outerRadius = 9.0f
		val innerRadius = outerRadius - padding
		val width = 148.0f
		val imageWidth = width - (padding * 2.0f)
		val imageHeight = getBannerImageHeight(nvg, imageWidth)
		val buttonHeight = 16.0f
		val height = computeBannerHeight(nvg, expand)
		this.cachedBannerHeight = height

		val x = sr.scaledWidth - width - 8.0f
		val y = sr.scaledHeight - height - 8.0f - offsetY
		val slideOffset = (width + 16.0f) * (1.0f - animation!!.valueFloat)

		this.cardX = x + slideOffset
		this.cardY = y
		this.cardWidth = width
		this.cardHeight = height

		nvg.save()
		nvg.translate(slideOffset, 0f)

		nvg.drawShadow(x, y, width, height, outerRadius)
		nvg.drawGradientRoundedRect(x, y, width, height, outerRadius, applyAlpha(currentColor.getColor1(), 220), applyAlpha(currentColor.getColor2(), 220))

		nvg.drawRoundedImage(iconImage!!, x + padding, y + padding, imageWidth, imageHeight, innerRadius)

		var cursorY = y + padding + imageHeight
		val hasTitle = title.isNotEmpty()
		val hasMessage = message.isNotEmpty()

		if (hasTitle) {
			cursorY += 5.0f
			nvg.drawText(title, x + padding, cursorY, Color.WHITE, 9.6f, Fonts.MEDIUM)
			cursorY += 11.0f
		}

		if (hasMessage) {
			cursorY += (if (hasTitle) 2.0f else 5.0f)
			nvg.drawTextBox(message, x + padding, cursorY, imageWidth, Color.WHITE, 7.6f, Fonts.REGULAR)
			cursorY += max(9.0f, nvg.getTextBoxHeight(message, 7.6f, Fonts.REGULAR, imageWidth))
		}

		if (expand > 0.02f && buttons.isNotEmpty()) {
			nvg.save()
			nvg.scissor(x, y, width, height)
			val btnY = cursorY + 4.0f - ((1.0f - expand) * 4.0f)
			drawButtons(nvg, x + padding, btnY, imageWidth, buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY)
			nvg.restore()
		}

		nvg.restore()
	}

	private fun drawStandardNotification(nvg: NanoVGManager, sr: ScaledResolution, currentColor: AccentColor, offsetY: Float, expand: Float, mouseX: Int, mouseY: Int) {
		val outerRadius = 6.0f
		val buttonPadding = 4.0f
		val innerRadius = outerRadius - buttonPadding
		val titleWidth = nvg.getTextWidth(title, 9.6f, Fonts.MEDIUM)
		val messageWidth = nvg.getTextWidth(message, 7.6f, Fonts.REGULAR)
		val baseWidth = max(titleWidth, messageWidth) + 31.0f

		val buttonHeight = 16.0f
		var maxWidth = baseWidth
		if (buttons.isNotEmpty() && expand > 0.01f) {
			val minButtonWidth = buttons.size * 52.0f + 12.0f
			if (minButtonWidth > baseWidth) {
				maxWidth = baseWidth + (minButtonWidth - baseWidth) * expand
			}
		}

		val height = 29.0f + expand * (buttonHeight + 6.0f)

		val x = sr.scaledWidth - maxWidth - 8.0f
		val y = sr.scaledHeight - height - 8.0f - offsetY
		val slideOffset = max(160.0f, maxWidth + 16.0f) * (1.0f - animation!!.valueFloat)

		this.cardX = x + slideOffset
		this.cardY = y
		this.cardWidth = maxWidth
		this.cardHeight = height

		nvg.save()
		nvg.translate(slideOffset, 0f)

		nvg.drawShadow(x, y, maxWidth, height, outerRadius)
		nvg.drawGradientRoundedRect(x, y, maxWidth, height, outerRadius, applyAlpha(currentColor.getColor1(), 220), applyAlpha(currentColor.getColor2(), 220))
		nvg.drawText(type.getIcon(), x + 5, y + 6f, Color.WHITE, 17f, Fonts.LUCIDE)
		nvg.drawText(title, x + 26, y + 6f, Color.WHITE, 9.6f, Fonts.MEDIUM)
		nvg.drawText(message, x + 26, y + 17.5f, Color.WHITE, 7.5f, Fonts.REGULAR)

		if (expand > 0.02f && buttons.isNotEmpty()) {
			nvg.save()
			nvg.scissor(x, y, maxWidth, height)
			val btnY = y + 30.0f - ((1.0f - expand) * 4.0f)
			drawButtons(nvg, x + buttonPadding, btnY, maxWidth - (buttonPadding * 2.0f), buttonHeight, innerRadius, slideOffset, expand, mouseX, mouseY)
			nvg.restore()
		}

		nvg.restore()
	}

	private fun drawButtons(nvg: NanoVGManager, startX: Float, startY: Float, totalWidth: Float, height: Float, radius: Float, slideOffset: Float, expand: Float, mouseX: Int, mouseY: Int) {
		val count = buttons.size
		if (count == 0) {
			return
		}

		val clampedExpand = max(0.0f, min(1.0f, expand))
		val gap = 4.0f
		val btnWidth = (totalWidth - (gap * (count - 1))) / count

		for (i in 0..<count) {
			val button: NotificationButton? = buttons[i]
			val bx = startX + i * (btnWidth + gap)
			button!!.setBounds(bx + slideOffset, startY, btnWidth, height)

			val hovered = buttonsVisible && button.isHovered(mouseX, mouseY)
			val bgAlpha = ((if (hovered) 75 else 40) * clampedExpand).toInt()
			val textAlpha = (255 * clampedExpand).toInt()
			val bg = Color(255, 255, 255, bgAlpha)
			val textColor = Color(255, 255, 255, textAlpha)

			nvg.drawRoundedRect(bx, startY, btnWidth, height, radius, bg)
			nvg.drawCenteredText(button.getLabel(), bx + (btnWidth / 2.0f), startY + (height / 2.0f), textColor, 7.5f, Fonts.MEDIUM)
		}
	}

	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int): Boolean {
		if (mouseButton != 0 || !buttonsVisible || buttonExpandAnimation.value < 0.5f || animation == null || !isShown()) {
			return false
		}

		for (button in buttons) {
			if (button!!.isHovered(mouseX, mouseY)) {
				button.getAction().run()
				if (button.isDismissOnClick()) {
					dismiss()
				}
				return true
			}
		}

		return false
	}

	fun dismiss() {
		animation?.setDirection(Direction.BACKWARDS)
	}

	fun show() {
		animation = EaseBackIn(300, 1.0, 0f)
		animation?.setDirection(Direction.FORWARDS)
		animation?.reset()
		buttonExpandAnimation.value = if (shouldShowButtons()) 1.0f else 0.0f
		timer.reset()
	}

	fun isShown(): Boolean {
		return animation != null && !animation!!.isDone(Direction.BACKWARDS)
	}

	fun isDismissing(): Boolean {
		return animation != null && animation!!.getDirection() == Direction.BACKWARDS
	}

	fun getAnimation(): Animation? {
		return animation
	}

	fun getTimer(): TimerUtils {
		return timer
	}

	fun getThumbnail(): File? {
		return thumbnail
	}
}
