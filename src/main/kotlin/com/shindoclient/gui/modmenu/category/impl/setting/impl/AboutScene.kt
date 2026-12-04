package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.management.nanovg.font.lucide.Lucide


class AboutScene(parent: SettingCategory): SettingScene(parent, TranslateText.ABOUT, TranslateText.ABOUT_DESCRIPTION, Lucide.Info, true) {

	override fun initGui() {}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		var yOff = 0f

		nvg.drawCenteredTextWithShadow(Shinconic.SHINDO, (getX() + getWidth() / 2).toFloat(), (getY() + 30).toFloat(), palette.getFontColor(ColorType.DARK).rgb, 5f, 30f, Fonts.SHINCONIC)

		yOff += nvg.getTextHeight(Shinconic.SHINDO, 30f, Fonts.SHINCONIC)

		nvg.drawCenteredTextWithShadow(ShindoMeta.CLIENT_NAME + "Client", (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.DARK).rgb, 5f, 14f, Fonts.MEDIUM)

		yOff += nvg.getTextHeight(ShindoMeta.CLIENT_NAME + "Client", 14f, Fonts.MEDIUM)

		nvg.drawCenteredTextWithShadow(String.format("%s (%s)", ShindoMeta.VERSION_NUMBER, ShindoMeta.VERSION_IDENTIFIER), (getX() + getWidth() / 2).toFloat(), getY() + 30 + yOff, palette.getFontColor(ColorType.NORMAL).rgb, 5f, 8f, Fonts.REGULAR)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val instance = getInstance()
	}
}
