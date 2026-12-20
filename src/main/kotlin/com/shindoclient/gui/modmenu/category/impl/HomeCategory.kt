package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.dsl.drawCenteredText
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.mouse.MouseUtils.isInside
import com.shindoclient.utils.mouse.Scroll
import java.awt.Color
import java.awt.Desktop
import java.net.URL
import kotlin.math.max


class HomeCategory(parent: GuiModMenu): Category(parent, TranslateText.HOME, Lucide.Home, false, false) {
	private val changelogScroll = Scroll()
	private val newsScroll = Scroll()


	public override fun initGui() {
		changelogScroll.resetAll()
		newsScroll.resetAll()
	}

	public override fun initCategory() {
		changelogScroll.resetAll()
		newsScroll.resetAll()
		getInstance().getDiscordStats().check()
	}

	var onlineColour: Color = Color(85, 155, 89, 255)
	var noColour: Color = Color(0, 0, 0, 0)

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		val currentColor = colorManager.getCurrentColor()
		val changelogManager = instance.getChangelogManager()
		val newsManager = instance.getNewsManager()
		val discStat = instance.getDiscordStats()
		val standardPadding = 8
		val outerPadding = 15

		// news
		var offsetNewsY = 0
		nvg.drawCardShell((this.getX() + outerPadding).toFloat(), (this.getY() + outerPadding).toFloat(), 200f, 250f, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.NEWS.getText(), (this.getX() + outerPadding + 8).toFloat(), (this.getY() + 15 + 8).toFloat(), palette.getFontColor(ColorType.DARK), 11f, Fonts.SEMIBOLD)

		nvg.drawRoundedRect((this.getX() + outerPadding).toFloat() + 6, (this.getY() + 15 + 8).toFloat() + nvg.getTextHeight(TranslateText.NEWS.getText(), 11f, Fonts.SEMIBOLD) + 2f, 188f, 2f, 2f, palette.getBackgroundColor(ColorType.LIGHT) )

		nvg.save()
		nvg.scissor((this.getX() + outerPadding).toFloat(), (this.getY() + outerPadding + 20).toFloat(), 200f, 230f)
		nvg.translate(0f, newsScroll.getValue())

		for (n in newsManager.getNews()) {
			val titleSize = nvg.getTextBoxHeight(n!!.getTitle(), 10f, Fonts.SEMIBOLD, 180f)
			nvg.drawTextBox(n.getTitle(), (this.getX() + outerPadding + 8).toFloat(), this.getY() + 43f + offsetNewsY, 180f, palette.getFontColor(ColorType.DARK), 10f, Fonts.SEMIBOLD)
			offsetNewsY += (titleSize).toInt()
			val subTitleSize = nvg.getTextBoxHeight(n.getSubTitle(), 8.5f, Fonts.MEDIUM, 180f)
			nvg.drawTextBox(n.getSubTitle(), (this.getX() + outerPadding + 8).toFloat(), this.getY() + 43f + offsetNewsY, 180f, palette.getFontColor(ColorType.DARK), 8.5f, Fonts.MEDIUM)
			offsetNewsY += (subTitleSize + 1).toInt()
			val bodySize = nvg.getTextBoxHeight(n.getBody(), 8f, Fonts.REGULAR, 180f)
			nvg.drawTextBox(n.getBody(), (this.getX() + outerPadding + 8).toFloat(), this.getY() + 43f + offsetNewsY, 180f, palette.getFontColor(ColorType.DARK), 8f, Fonts.REGULAR)
			offsetNewsY += (bodySize + 9).toInt()
		}
		nvg.restore()

		if (isInside(mouseX, mouseY, (this.getX() + outerPadding).toDouble(), (this.getY() + outerPadding).toDouble(), 200.0, 250.0)) {
			newsScroll.onScroll()
		}
		newsScroll.onAnimation()
		newsScroll.setMaxScroll(max(offsetNewsY - 225, 0).toFloat())

		// shadow
		//nvg.drawVerticalGradientRect((this.getX() + outerPadding + 8).toFloat(), (this.getY() + outerPadding + 20).toFloat(), (200 - 16).toFloat(), 8f, palette.getBackgroundColor(ColorType.DARK), noColour)
		//nvg.drawVerticalGradientRect((this.getX() + outerPadding + 8).toFloat(), (this.getY() + outerPadding + 250 - 8).toFloat(), (200 - 16).toFloat(), 8f, noColour, palette.getBackgroundColor(ColorType.DARK))


		// Changelog
		var offsetChangelogY = 0

		nvg.drawCardShell((this.getX() + 230).toFloat(), (this.getY() + outerPadding).toFloat(), 174f, 151f, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(TranslateText.CHANGELOG.getText(), (this.getX() + 230 + 8).toFloat(), (this.getY() + 15 + 8).toFloat(), palette.getFontColor(ColorType.DARK), 11f, Fonts.SEMIBOLD)

		nvg.drawRoundedRect((this.getX() + 230).toFloat() + 6,  (this.getY() + 15 + 8).toFloat() + nvg.getTextHeight(TranslateText.CHANGELOG.getText(), 11f, Fonts.SEMIBOLD) + 2f, 162f, 2f, 2f, palette.getBackgroundColor(ColorType.LIGHT) )

		nvg.save()
		nvg.scissor((this.getX() + 230).toFloat(), (this.getY() + outerPadding + 22).toFloat(), 174f, 129f)
		nvg.translate(0f, changelogScroll.getValue())

		for (c in changelogManager.getChangelogs()) {
			val tbSize = nvg.getTextBoxHeight(c!!.getText(), 8f, Fonts.MEDIUM, (174 - 33).toFloat())
			nvg.drawRoundedRect((this.getX() + 230 + 8).toFloat(), this.getY() + 42 + offsetChangelogY + ((tbSize / 2) - 4), 13f, 13f, 7f, c.getType().getColor())
			nvg.drawCenteredText(c.getType().getText(), this.getX() + 230 + 8 + (13 / 2f), this.getY() + 44f + offsetChangelogY + ((tbSize / 2) - 3) + 3.5f, Color.WHITE, 7, Fonts.LUCIDE)
			nvg.drawTextBox(c.getText(), (this.getX() + 230 + 25).toFloat(), this.getY() + 45f + offsetChangelogY, (174 - 33).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
			offsetChangelogY += (tbSize + 9).toInt()
		}
		nvg.restore()
		if (offsetChangelogY > 130 && isInside(mouseX, mouseY, (this.getX() + 230).toDouble(), (this.getY() + outerPadding).toDouble(), 174.0, 151.0)) {
			changelogScroll.onScroll()
		}
		changelogScroll.onAnimation()
		changelogScroll.setMaxScroll(max(offsetChangelogY - 120, 0).toFloat())

		//nvg.drawVerticalGradientRect((this.getX() + 230 + 8).toFloat(), (this.getY() + outerPadding + 20).toFloat(), (174 - 16).toFloat(), 8f, palette.getBackgroundColor(ColorType.DARK), noColour)
		//nvg.drawVerticalGradientRect((this.getX() + 230 + 8).toFloat(), (this.getY() + outerPadding + 151 - 8).toFloat(), (174 - 16).toFloat(), 8f, noColour, palette.getBackgroundColor(ColorType.DARK))


		// Discord
		val discordStartX = this.getX() + 230
		val discordStartY = this.getY() + 179
		val discordWidth = 174 //bg
		nvg.drawCardShell(discordStartX.toFloat(), discordStartY.toFloat(), discordWidth.toFloat(), 86f, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT)) // Discord branding
		nvg.drawRoundedRectVarying((discordStartX + discordWidth - 22).toFloat(), discordStartY.toFloat(), 22f, 22f, 0f, 8f, 8f, 0f, Color(114, 137, 214))
		nvg.drawCenteredText(Icons.Discord, discordStartX + discordWidth - 11, discordStartY + 4 + 7, Color.WHITE, 14f, Fonts.ICONS) // txt
		nvg.drawText(TranslateText.JOIN_OUR_DISCORD_SERVER.getText(), (discordStartX + standardPadding).toFloat(), (discordStartY + standardPadding).toFloat(), palette.getFontColor(ColorType.DARK), 11f, Fonts.SEMIBOLD)
		nvg.drawTextBox(TranslateText.DISCORD_DESCRIPTION.getText(), (discordStartX + standardPadding).toFloat(), (discordStartY + 26).toFloat(), (discordWidth - 16).toFloat(), palette.getFontColor(ColorType.DARK), 8f, Fonts.REGULAR) // stats
		if (discStat.getMemberCount() != -1) {
			nvg.drawRoundedRect((discordStartX + 10).toFloat(), (discordStartY + 66).toFloat(), 6f, 6f, 3f, onlineColour)
			nvg.drawRoundedGlow((discordStartX + 10).toFloat(), (discordStartY + 66).toFloat(), 6f, 6f, 3f, onlineColour, 7)
			nvg.drawTextGlowing(discStat.getMemberCount().toString() + " Members", (discordStartX + 20).toFloat(), (discordStartY + 62).toFloat(), onlineColour, 4f, 8f, Fonts.REGULAR)
			nvg.drawTextGlowing(discStat.getMemberOnline().toString() + " Online", (discordStartX + 20).toFloat(), (discordStartY + 70).toFloat(), onlineColour, 4f, 8f, Fonts.REGULAR)
		} // join button
		nvg.drawRoundedRect((discordStartX + discordWidth - 60).toFloat(), (discordStartY + 60).toFloat(), 52f, 18f, 9f, Color(114, 137, 214))
		nvg.drawCenteredText(TranslateText.JOIN.getText() + " >", (discordStartX + discordWidth - 60 + (52 / 2)).toFloat(), discordStartY + 66 + 3.5f, Color.WHITE, 7f, Fonts.REGULAR)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		val discordStartX = this.getX() + 230
		val discordStartY = this.getY() + 179
		if (mouseButton == 0 && isInside(mouseX, mouseY, (discordStartX + 174 - 60).toDouble(), (discordStartY + 60).toDouble(), 52.0, 18.0)) {
			try {
				Desktop.getDesktop().browse(URL(ShindoMeta.SITE + "/discord").toURI())
			} catch (e: Exception) {
				ShindoLogger.warn("Failed to open discord link.", e)
			}
		}
	}
}
