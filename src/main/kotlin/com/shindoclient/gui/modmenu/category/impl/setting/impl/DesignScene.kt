package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.dsl.drawCenteredIcon
import com.shindoclient.dsl.getBackgroundColors
import com.shindoclient.dsl.getFontColors
import com.shindoclient.dsl.isInside
import com.shindoclient.dsl.scissor
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.Theme
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.impl.CompComboBox
import com.shindoclient.ui.comp.impl.CompSlider
import com.shindoclient.ui.comp.impl.CompToggleButton
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.utils.render.GridUtils
import java.awt.Color
import kotlin.math.max
import kotlin.math.min


class DesignScene(parent: SettingCategory): SettingScene(parent, TranslateText.APPEARANCE, TranslateText.APPEARANCE_DESCRIPTION, Lucide.TvMinimal, true) {
	private val sceneScroll = Scroll()

	private lateinit var modTheme: CompComboBox
	private lateinit var uiBlur: CompToggleButton
	private lateinit var blurStrength: CompSlider

	override fun initGui() {
		modTheme = CompComboBox(110f, InternalSettingsMod.getInstance().getModThemeSetting())
		uiBlur = CompToggleButton(InternalSettingsMod.getInstance().getBlurSetting())
		blurStrength = CompSlider(0f, 0f, InternalSettingsMod.getInstance().getBlurStrengthSetting(), 75f)
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val currentColor = colorManager.getCurrentColor()

		val blurEnabled = InternalSettingsMod.getInstance().getBlurSetting().isToggled()

		if (MouseUtils.isInside(mouseX, mouseY, getX(), getY(), getWidth(), getHeight())) {
			sceneScroll.onScroll()
		}

		sceneScroll.onAnimation()

		nvg.save()
		nvg.scissor(getX(), getY(), getWidth(), getHeight())
		nvg.translate(0f, sceneScroll.getValue())


		val themeStartX = getX() + 12f
		val themeStartY = getY() + 28f

		val themeGridHeight = GridUtils.getGridHeight(Theme.entries.size, themeColumns, themeHeight.toInt(), themePadding.toInt())

		val themePanelHeight = 40f + themeGridHeight

		nvg.drawCardShell(getX().toFloat() + 2f, getY().toFloat() + 2f , getWidth().toFloat() - 4f, themePanelHeight - 2f, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.THEME.getText(), (getX() + 8).toFloat(), getY() + 8f, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

		Theme.entries.forEachIndexed { index, theme ->
			val x = themeStartX + GridUtils.getGridX(index, themeColumns, themeWidth, themePadding)
			val y = themeStartY + GridUtils.getGridY(index, themeColumns, themeHeight, themePadding)

			val selected = theme == colorManager.getTheme()

			val hovered = MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + sceneScroll.getValue()).toDouble(), themeWidth.toDouble(), themeHeight.toDouble())

			theme.getAnimation().setAnimation(if (selected) 1.0f else 0.0f, 16.0)
			nvg.drawRoundedRect(x, y, themeWidth, themeHeight, 10f, theme.getBackgroundColor(ColorType.NORMAL))
			nvg.drawGradientRoundedRect(x, y, themeWidth, themeHeight, 10f, theme.getBackgroundColor(ColorType.DARKEST), theme.getBackgroundColor(ColorType.LIGHTEST))
			nvg.drawRoundedRect(x + 12f, y + 16f, themeWidth - 24f, 12f, 4f, applyAlpha(theme.getFontColor(ColorType.DARKEST), 210))
			nvg.drawRoundedRect(x + 12f, y + 34f, themeWidth - 24f, 7f, 3f, applyAlpha(theme.getFontColor(ColorType.NORMAL), 190))

			nvg.drawHorizontalPalette(x + 10 , y + themeHeight - 32f, themeSize, 8f, theme.getBackgroundColors())
			nvg.drawHorizontalPalette(x + 60,  y + themeHeight - 32f, themeSize, 8f, theme.getFontColors())

			val labelWidth = if (selected) themeWidth - 38f else themeWidth - 24f
			val label = nvg.getLimitText(theme.getName(), 9.5f, Fonts.MEDIUM, labelWidth)
			nvg.drawText(label, x + 12f, y + themeHeight - 17f, Color.WHITE, 9.5f, Fonts.MEDIUM)

			if (selected) {
				nvg.drawText(Lucide.Check, x + themeWidth - 18f, y + themeHeight - 17f, applyAlpha(palette.getFontColor(ColorType.DARK), min(255, 180 + (theme.getAnimation().value * 60f).toInt())), 12f, Fonts.LUCIDE)
			} else if (hovered) {
				nvg.drawGradientOutlineRoundedRect(x, y, themeWidth, themeHeight, 10f, 1.5f, currentColor.getColor1(), currentColor.getColor2())
			}
		}

		val accentTitleY = themeStartY + themeGridHeight + 32f

		val accentStartX = getX() + 12f
		val accentStartY = accentTitleY + 20f

		val colors = colorManager.getColors()

		val accentGridHeight = GridUtils.getGridHeight(colors.size, accentColumns, accentSize.toInt(), accentPadding.toInt())

		val accentPanelHeight = 40f + accentGridHeight

		nvg.drawCardShell(getX().toFloat() + 2f, accentTitleY - 8f, getWidth().toFloat() - 4f, accentPanelHeight, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.ACCENT_COLOR.getText(), (getX() + 8).toFloat(), accentTitleY, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)


		colors.forEachIndexed { index, color ->
			val x = accentStartX + GridUtils.getGridX(index, accentColumns, accentSize, accentPadding)
			val y = accentStartY + GridUtils.getGridY(index, accentColumns, accentSize, accentPadding)

			color.getAnimation().setAnimation(if (color == currentColor) 1.0f else 0.0f, 16.0)

			nvg.drawGradientRoundedRect(x, y, accentSize, accentSize, accentSize / 2f, color.getColor1(), color.getColor2())
			nvg.drawCenteredIcon(Lucide.Check, x + accentSize / 2f, y + accentSize / 2f, Color(255, 255, 255, (color.getAnimation().value * 255).toInt()), 16)
		}

		val hudThemeY = accentStartY + accentGridHeight + 32f

		nvg.drawCardShell(getX().toFloat() + 2f, hudThemeY, getWidth().toFloat() - 4f, 41f, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.HUD_THEME.getText(), (getX() + 8).toFloat(), hudThemeY + 15f, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

		modTheme.setX((getX() + getWidth() - 120).toFloat())
		modTheme.setY(hudThemeY + 12.5f)
		modTheme.draw(mouseX, mouseY, partialTicks)

		val blurY = hudThemeY + 56f

		nvg.drawCardShell(getX().toFloat() + 2f, blurY, getWidth().toFloat() - 4f, 41f, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.UI_BLUR.getText(), (getX() + 8).toFloat(), blurY + 15, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

		uiBlur.setX((getX() + getWidth() - 44).toFloat())
		uiBlur.setY(blurY + 12.5f)
		uiBlur.draw(mouseX, mouseY, partialTicks)

		val contentBottom: Float

		if (blurEnabled) {
			val strengthY = blurY + 56f

			nvg.drawCardShell(getX().toFloat() + 2f, strengthY, getWidth().toFloat() - 4f, 41f, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
			nvg.drawText(TranslateText.BLUR_STRENGTH.getText(), (getX() + 8).toFloat(), strengthY + 15, palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)

			blurStrength.setX(getX() + getWidth() - blurStrength.getWidth().toFloat() - 10f)
			blurStrength.setY(strengthY + 41f / 2f - blurStrength.getHeight().toFloat() / 2f)

			blurStrength.draw(mouseX, mouseY, partialTicks)

			contentBottom = strengthY + 41f
		} else {
			contentBottom = blurY + 41f
		}

		nvg.restore()

		val totalContentHeight = contentBottom - getY()
		sceneScroll.setMaxScroll(max(0f, totalContentHeight - getHeight()))
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val instance = getInstance()
		val colorManager = instance.getColorManager()

		if (mouseButton == 0 && MouseUtils.isInside(mouseX, mouseY, getX(), getY(), getWidth(), getHeight())) {
			val scrollOffset = sceneScroll.getValue()

			val themeStartX = getX() + 12f
			val themeStartY = getY() + 28f

			Theme.entries.forEachIndexed { index, theme ->
				val x = themeStartX + GridUtils.getGridX(index, themeColumns, themeWidth, themePadding)
				val y = themeStartY + GridUtils.getGridY(index, themeColumns, themeHeight, themePadding)

				if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + scrollOffset).toDouble(), themeWidth.toDouble(), themeHeight.toDouble())) {
					colorManager.setTheme(theme)
				}
			}

			val themeGridHeight = GridUtils.getGridHeight(Theme.entries.size, themeColumns, themeHeight.toInt(), themePadding.toInt())

			val accentTitleY = themeStartY + themeGridHeight + 32f
			val accentStartX = getX() + 12f
			val accentStartY = accentTitleY + 20f

			colorManager.getColors().forEachIndexed { index, color ->
					val x = accentStartX + GridUtils.getGridX(index, accentColumns, accentSize, accentPadding)
					val y = accentStartY + GridUtils.getGridY(index, accentColumns, accentSize, accentPadding)

					if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + scrollOffset).toDouble(), accentSize.toDouble(), accentSize.toDouble())) {
						colorManager.setCurrentColor(color)
					}
				}
		}

		modTheme.mouseClicked(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)
		uiBlur.mouseClicked(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)

		if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
			blurStrength.mouseClicked(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)
		}
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		modTheme.mouseReleased(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)
		uiBlur.mouseReleased(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)

		if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
			blurStrength.mouseReleased(mouseX, mouseY - sceneScroll.getValue().toInt(), mouseButton)
		}
	}

	@Suppress("ConstPropertyName")
	companion object {
		private const val themeSize = 12f
		private const val themeColumns = 3
		private const val themeWidth = 116f
		private const val themeHeight = 88f
		private const val themePadding = 8f

		private const val accentColumns = 9
		private const val accentSize = 32f
		private const val accentPadding = 8f
	}
}
