package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.music.SpotifyConnectionStatus
import com.shindoclient.management.music.data.SpotifyTrackData
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard
import java.awt.Color

class SpotifyCategory(parent: GuiModMenu): Category(parent, TranslateText.SPOTIFY, Lucide.Music, false, true) {
	private var buttonX = 0f
	private var buttonY = 0f
	private var buttonWidth = 0f
	private var buttonHeight = 0f
	private var searchQuery = ""
	private var searchFocused = false
	private var searchX = 0f
	private var searchY = 0f
	private var searchWidth = 0f
	@Volatile private var results: List<SpotifyTrackData> = emptyList()

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val shindo = getInstance()
		val nvg = shindo.getNanoVGManager()
		val palette = shindo.getColorManager().getPalette()
		val manager = shindo.getMusicManager()
		val status = manager.getStatus()
		val cardX = getX() + 16f
		val cardY = getY() + 18f
		val cardWidth = (getWidth() - 32).toFloat()
		val cardHeight = 112f

		nvg.drawCardShell(cardX, cardY, cardWidth, cardHeight, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawIcon(Lucide.Music, cardX + 13f, cardY + 13f, Color(30, 215, 96), 18f)
		nvg.drawText("Spotify", cardX + 39f, cardY + 12f, palette.getFontColor(ColorType.DARK), 12f, Fonts.SEMIBOLD)
		val [label, color, description] = when (status) {
			SpotifyConnectionStatus.CONNECTED    -> Triple("Connected", Color(30, 190, 90), "Your Spotify account is ready to use.")
			SpotifyConnectionStatus.AUTHORIZING  -> Triple("Connecting...", Color(225, 175, 65), "Complete the authorization in your browser.")
			SpotifyConnectionStatus.ERROR        -> Triple("Connection failed", Color(220, 85, 85), manager.getLastError() ?: "Try connecting again.")
			SpotifyConnectionStatus.DISCONNECTED -> Triple("Not connected", palette.getFontColor(ColorType.NORMAL), "Connect your account to browse Spotify music.")
		}
		nvg.drawText(label, cardX + 13f, cardY + 44f, color, 9f, Fonts.MEDIUM)
		nvg.drawTextBox(description, cardX + 13f, cardY + 62f, cardWidth - 26f, palette.getFontColor(ColorType.NORMAL), 8f, Fonts.REGULAR)

		buttonWidth = if (status == SpotifyConnectionStatus.CONNECTED) 94f else 104f
		buttonHeight = 22f
		buttonX = cardX + cardWidth - buttonWidth - 13f
		buttonY = cardY + cardHeight - buttonHeight - 12f
		val buttonText = when (status) {
			SpotifyConnectionStatus.CONNECTED   -> "Disconnect"
			SpotifyConnectionStatus.AUTHORIZING -> "Waiting..."
			else                                -> "Connect Spotify"
		}
		nvg.drawRoundedRect(buttonX, buttonY, buttonWidth, buttonHeight, 6f, if (status == SpotifyConnectionStatus.CONNECTED) palette.getBackgroundColor(ColorType.NORMAL) else Color(30, 145, 75))
		nvg.drawCenteredText(buttonText, buttonX + buttonWidth / 2f, buttonY + 8f, Color.WHITE, 8f, Fonts.MEDIUM)

		val searchY = cardY + cardHeight + 18f
		searchX = cardX
		this.searchY = searchY
		searchWidth = cardWidth - 80f
		nvg.drawRoundedRect(searchX, searchY, searchWidth, 22f, 6f, palette.getBackgroundColor(ColorType.DARK))
		val hint = searchQuery.ifEmpty { "Search tracks" }
		nvg.drawText(hint, searchX + 8f, searchY + 7f, palette.getFontColor(if (searchQuery.isEmpty()) ColorType.NORMAL else ColorType.DARK), 8f, Fonts.REGULAR)
		val searchButtonX = searchX + searchWidth + 6f
		nvg.drawRoundedRect(searchButtonX, searchY, 74f, 22f, 6f, Color(30, 145, 75))
		nvg.drawCenteredText("Search", searchButtonX + 37f, searchY + 7f, Color.WHITE, 8f, Fonts.MEDIUM)
		results.take(2).forEachIndexed { index, (val name, val artists) ->
			val rowY = searchY + 28f + index * 24f
			nvg.drawText(name, cardX + 2f, rowY, palette.getFontColor(ColorType.DARK), 8f, Fonts.MEDIUM)
			nvg.drawText(artists.joinToString(", "), cardX + 2f, rowY + 10f, palette.getFontColor(ColorType.NORMAL), 7f, Fonts.REGULAR)
		}
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton != 0) return
		val manager = getInstance().getMusicManager()
		if (isInside(mouseX, mouseY, searchX.toDouble(), searchY.toDouble(), searchWidth.toDouble(), 22.0)) {
			searchFocused = true
			return
		}
		searchFocused = false
		if (isInside(mouseX, mouseY, (searchX + searchWidth + 6f).toDouble(), searchY.toDouble(), 74.0, 22.0)) {
			results = emptyList()
			manager.searchTracks(searchQuery) { results = it }
			return
		}
		if (!isInside(mouseX, mouseY, buttonX.toDouble(), buttonY.toDouble(), buttonWidth.toDouble(), buttonHeight.toDouble())) return
		when (manager.getStatus()) {
			SpotifyConnectionStatus.CONNECTED   -> manager.disconnect()
			SpotifyConnectionStatus.AUTHORIZING -> Unit
			else                                -> manager.connect()
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (!searchFocused) return
		when (keyCode) {
			Keyboard.KEY_RETURN -> {
				results = emptyList()
				getInstance().getMusicManager().searchTracks(searchQuery) { results = it }
				searchFocused = false
			}

			Keyboard.KEY_BACK   -> if (searchQuery.isNotEmpty()) searchQuery = searchQuery.dropLast(1)
			Keyboard.KEY_ESCAPE -> searchFocused = false
			else                -> if (!Character.isISOControl(typedChar) && searchQuery.length < 80) searchQuery += typedChar
		}
	}
}
