package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.dsl.isInside
import com.shindoclient.dsl.setAnimation
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.mouse.MouseUtils


class AboutScene(parent: SettingCategory): SettingScene(parent, TranslateText.ABOUT, TranslateText.ABOUT_DESCRIPTION, Lucide.Info, true) {

	private val credits = ArrayList<Credits>()

	override fun initGui() {
		credits.clear()
		credits.add(Credits("GlideClient", "base of the ShindoClient.", "https://github.com/GlideClient/client"))

	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		var yOff = 0f

		nvg.drawCenteredTextWithShadow(Icons.Shindo, (getX() + getWidth() / 2).toFloat(), (getY() + 30).toFloat(), palette.getFontColor(ColorType.DARK).rgb, 5f, 30f, Fonts.ICONS)

		yOff += nvg.getTextHeight(Icons.Shindo, 30f, Fonts.ICONS)

		nvg.drawCenteredTextWithShadow(ShindoMeta.CLIENT_NAME + "Client", (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.DARK).rgb, 5f, 14f, Fonts.MEDIUM)

		yOff += nvg.getTextHeight(ShindoMeta.CLIENT_NAME + "Client", 14f, Fonts.MEDIUM)

		nvg.drawCenteredTextWithShadow(String.format("%s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER), (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.NORMAL).rgb, 5f, 8f, Fonts.REGULAR)

		yOff +=  nvg.getTextHeight(String.format("%s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER), 8f, Fonts.REGULAR)

		nvg.drawRoundedRect(getX() + 12f, getY() + 30 + yOff, getWidth() - 24f, 4f, 4f, palette.getBackgroundColor(ColorType.DARK))

		yOff += 12

		for (c in credits) {
			nvg.drawRoundedRect(getX() + 12f, getY() + 30 + yOff, getWidth() - 24f, 20f, 6f, palette.getBackgroundColor(ColorType.DARK))
			nvg.drawText(c.author, getX() + 20f, getY() + 30 + yOff + nvg.getTextHeight(c.author, 10f, Fonts.REGULAR) / 2f, palette.getFontColor(ColorType.DARK).rgb, 10f, Fonts.REGULAR)
			nvg.drawCenteredText(c.description, getX() + (getWidth() / 2f), getY() + 30 + yOff + nvg.getTextHeight(c.description, 10f, Fonts.REGULAR), palette.getFontColor(ColorType.DARK), 10f, Fonts.REGULAR)

			c.hoverAnimation.setAnimation(if (MouseUtils.isInside(mouseX, mouseY, getX() + getWidth() - 76f, getY() + 32 + yOff, 60f, 16f)) 1.0f else 0.0f, 120)

			nvg.drawRoundedRect(getX() + getWidth() - 76f, getY() + 32 + yOff, 60f, 16f, 4f, ColorUtils.applyAlpha(palette.getBackgroundColor(ColorType.NORMAL), 200 + (c.hoverAnimation.value * 55).toInt()))
			nvg.drawCenteredText("Link", getX() + (getWidth() - 45f) , getY() + 32 + yOff + nvg.getTextHeight("Link", 9.5f, Fonts.SEMIBOLD), palette.getFontColor(ColorType.DARK).rgb, 9.5f, Fonts.SEMIBOLD)

			yOff += 24f
		}
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val instance = getInstance()
	}

	inner class Credits {
		internal val hoverAnimation = SimpleAnimation()

		internal val author: String
		internal val description: String
		internal val projectUrl: String

		constructor(author: String, description: String, projectUrl: String) {
			this.author = author
			this.description = description
			this.projectUrl = projectUrl
		}
	}
}
