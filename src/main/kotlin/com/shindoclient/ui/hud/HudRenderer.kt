package com.shindoclient.ui.hud

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.ColorUtils.interpolateColors
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.Minecraft
import java.awt.Color

/** Theme-aware HUD drawing, shared by HUD mods and addon HUD elements. Coordinates are screen coordinates. */
object HudRenderer {

	fun drawBackground(x: Float, y: Float, width: Float, height: Float, radius: Float, scale: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val currentColor = colorManager.getCurrentColor()
		val setting = InternalSettingsMod.getInstance().getModThemeSetting()
		val theme = setting.getOption()

		val isNormal = theme.getTranslate() == TranslateText.NORMAL
		val isVanilla = theme.getTranslate() == TranslateText.VANILLA
		val isGlow = theme.getTranslate() == TranslateText.GLOW
		val isVanillaGlow = theme.getTranslate() == TranslateText.VANILLA_GLOW
		val isOutline = theme.getTranslate() == TranslateText.OUTLINE
		val isOutlineGlow = theme.getTranslate() == TranslateText.OUTLINE_GLOW
		val isShadow = theme.getTranslate() == TranslateText.SHADOW
		val isDark = theme.getTranslate() == TranslateText.DARK
		val isLight = theme.getTranslate() == TranslateText.LIGHT
		val isRect = theme.getTranslate() == TranslateText.RECT
		val isModern = theme.getTranslate() == TranslateText.MODERN
		val isSimpGrad = theme.getTranslate() == TranslateText.GRADIENT_SIMPLE
		val isBlur = InternalSettingsMod.getInstance().getBlurSetting().isToggled()

		if (isBlur && Minecraft.getMinecraft().currentScreen !is GuiEditHUD) Blur.drawBlurMod(x, y, width, height, radius)

		if (isNormal || isVanilla || isShadow || isDark || isLight || isModern) {
			nvg.drawShadow(x, y, width, height, radius - 0.75f)
		} else if (isGlow || isVanillaGlow) {
			nvg.drawGradientShadow(x, y, width, height, radius, currentColor.getColor1(), currentColor.getColor2())
		} else if (isOutline || isOutlineGlow) {
			if (isOutline) {
				nvg.drawShadow(x - 2, y - 2, width + 4, height + 4, radius + 2)
			} else {
				nvg.drawGradientShadow(x - 2, y - 2, width + 4, height + 4, radius + 2, currentColor.getColor1(), currentColor.getColor2())
			}
		}

		if (isOutline || isOutlineGlow) {
			nvg.drawGradientOutlineRoundedRect(x - 1, y - 1, width + 2, height + 2, radius + 1, 1.5f, currentColor.getColor1(), currentColor.getColor2())
		}

		if (isVanilla || isVanillaGlow || isOutline || isOutlineGlow) {
			nvg.drawRoundedRect(x, y, width, height, radius, Color(0, 0, 0, 100))
		} else if (isNormal || isGlow) {
			nvg.drawGradientRoundedRect(x, y, width, height, radius, applyAlpha(currentColor.getColor1(), 220), applyAlpha(currentColor.getColor2(), 220))
		} else if (isLight) {
			nvg.drawRoundedRect(x, y, width, height, radius, Color(240, 240, 240, 220))
		} else if (isDark) {
			nvg.drawRoundedRect(x, y, width, height, radius, Color(20, 20, 20, 220))
		}
		if (isRect || isSimpGrad) {
			nvg.drawRect(x, y, width, height, Color(20, 20, 20, 165))
		}
		if (isSimpGrad) {
			nvg.drawHorizontalGradientRect(x, y - (2 * scale), width, (2 * scale), interpolateColors(8, 0, currentColor.getColor1(), currentColor.getColor2()), interpolateColors(10, 20, currentColor.getColor1(), currentColor.getColor2()))
		}
		if (isModern) {
			nvg.drawRoundedRect(x, y, width, height, radius, Color(0, 0, 0, 110))
			nvg.drawOutlineRoundedRect(x, y, width, height, radius, .5f, Color(255, 255, 255, 80))
		}
	}

	/** [originX]/[originY] are the element position; [addX], [addY] and [size] are unscaled. */
	fun drawText(text: String, originX: Float, originY: Float, addX: Float, addY: Float, size: Float, scale: Float, font: Font, color: Color) {
		var offsetX = addX
		var offsetY = addY
		if (font === Fonts.MOJANGLES) {
			offsetX -= 0.5f
			offsetY -= 1.3f
		}

		val nvg = getInstance().getNanoVGManager()
		val x = originX + (offsetX * scale)
		val y = originY + (offsetY * scale)
		val theme = InternalSettingsMod.getInstance().getModThemeSetting().getOption()

		if (theme.getTranslate() == TranslateText.TEXT) {
			nvg.save()
			nvg.fontBlur(20f)
			nvg.drawText(text, x, y, Color(0, 0, 0, 150), size * scale, font)
			nvg.restore()
		}

		nvg.drawText(text, x, y, color, size * scale, font)
	}

	fun fontColor(alpha: Int = 255): Color {
		val theme = InternalSettingsMod.getInstance().getModThemeSetting().getOption()

		if (theme.getTranslate() == TranslateText.DARK || theme.getTranslate() == TranslateText.LIGHT) {
			return getInstance().getColorManager().getCurrentColor().getInterpolateColor(alpha)
		}

		return Color(255, 255, 255, alpha)
	}

	/** @param weight 1 regular, 2 medium, 3 semibold. */
	fun font(weight: Int): Font {
		if (InternalSettingsMod.getInstance().getMCHUDFont().isToggled()) return Fonts.MOJANGLES
		return when (weight) {
			2 -> Fonts.MEDIUM
			3 -> Fonts.SEMIBOLD
			else -> Fonts.REGULAR
		}
	}
}
