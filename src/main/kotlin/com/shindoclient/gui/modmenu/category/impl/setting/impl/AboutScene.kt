package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.dsl.setAnimation
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.types.Rect
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.Multithreading
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.utils.network.HttpUtils
import java.awt.Color
import java.awt.Desktop
import java.io.File
import java.net.URI
import kotlin.math.max


class AboutScene(parent: SettingCategory): SettingScene(parent, TranslateText.ABOUT, TranslateText.ABOUT_DESCRIPTION, Lucide.Info, true) {

	private val scroll = Scroll()
	private var contentHeight = 0f

	private val credits = listOf(
		Credit(
			"GlideClient",
			listOf("Original base of Shindo Client"),
			listOf("client"),
		),
		Credit(
			"usefulness",
			listOf("Maintainer of the webp-imageio fork", "Upstream of Shindo Client's Java 8 WebP fork"),
			listOf("webp-imageio"),
		),
		Credit(
			"thefightagainstmalware",
			listOf("Base of Shindo Client's ForgeGradle plugin", "Base of Shindo Client's MixinGradle plugin"),
			listOf("ForgeGradle", "MixinGradle"),
		),
	)

	private val stack = listOf(
		Technology("Kotlin", "Primary language of the client", "JetBrains/kotlin"),
		Technology("Mixin", "Bytecode injection into the game", "SpongePowered/Mixin"),
		Technology("Gradle", "Build system", "gradle/gradle"),
		Technology("ForgeGradle", "Minecraft 1.8.9 toolchain, maintained as a Shindo fork", "ShindoClient/ForgeGradle"),
		Technology("MixinGradle", "Mixin build integration and refmaps, maintained as a Shindo fork", "ShindoClient/MixinGradle"),
		Technology("Shadow", "Bundles dependencies into a single JAR", "GradleUp/shadow"),
		Technology("LWJGL 3", "Native bindings, shipped through the lwjgl3-compat module", "LWJGL/lwjgl3"),
		Technology("NanoVG", "Vector graphics rendering for the UI", "memononen/nanovg"),
		Technology("Addon API", "Public API for community addons", "ShindoClient/AddonAPI"),
		Technology("OkHttp", "HTTP client for requests and downloads", "square/okhttp"),
		Technology("OSHI", "Hardware and system information", "oshi/oshi"),
		Technology("WebP ImageIO", "Shindo fork of usefulness/webp-imageio, adapted for Java 8", "ShindoClient/webp-imageio"),
		Technology("Discord IPC", "Discord Rich Presence, a fork of jagrosh's DiscordIPC maintained by the Glide team", "GlideClient/discord-ipc"),
	)

	override fun initGui() {
		scroll.resetAll()
		(credits.map { it.author } + stack.map { it.owner }).distinct().forEach { loadAvatar(it) }
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val nvg = getInstance().getNanoVGManager()
		val palette = getInstance().getColorManager().getPalette()

		val viewTop = getY() - VIEW_BLEED
		val viewHeight = getHeight() + VIEW_BLEED * 2
		val maxScroll = max(0f, contentHeight - viewHeight)

		scroll.setMaxScroll(maxScroll)
		scroll.onScroll()
		scroll.onAnimation()

		val offset = (-scroll.getValue()).coerceIn(0f, maxScroll)
		val x = getX() + CARD_INSET
		val width = getWidth() - CARD_INSET * 2
		val top = viewTop + VIEW_BLEED - offset

		val hoverX = mouseX.toFloat()
		val hoverY = if (isInViewport(mouseY)) mouseY.toFloat() else -1f

		nvg.save()
		nvg.intersectScissor(getX() - VIEW_BLEED, viewTop, getWidth() + VIEW_BLEED * 2, viewHeight)

		var y = drawHeader(nvg, x, top, width)
		// TODO: ADD TRANSLATE KEY
		y = drawSectionTitle(nvg, Lucide.Layers, "Tech Stack", x, y + 10f)

		y = drawStack(nvg, x, y, width, hoverX, hoverY)

		// TODO: ADD TRANSLATE KEY
		y = drawSectionTitle(nvg, Lucide.Heart, "Credits", x, y + 10f)

		for (credit in credits) {
			y = drawCredit(nvg, credit, x, y, width, hoverX, hoverY) + CARD_GAP
		}

		nvg.restore()

		contentHeight = y - CARD_GAP + offset - viewTop + VIEW_BLEED

		nvg.drawScrollbar(
			getX() + getWidth() + 5f,
			viewTop + 4f,
			3f,
			viewHeight - 8f,
			contentHeight,
			offset,
			ColorUtils.applyAlpha(palette.getBackgroundColor(ColorType.DARK), 160),
			ColorUtils.applyAlpha(palette.getFontColor(ColorType.NORMAL), 160),
		)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton != 0 || !isInViewport(mouseY)) return

		val px = mouseX.toFloat()
		val py = mouseY.toFloat()

		val technology = stack.firstOrNull { it.bounds.contains(px, py) }
		if (technology != null) {
			openLink("https://github.com/${technology.repository}")
			return
		}

		for (credit in credits) {
			if (credit.authorBounds.contains(px, py)) {
				openLink(credit.profileUrl)
				return
			}

			val repository = credit.repositories.firstOrNull { it.bounds.contains(px, py) } ?: continue
			openLink("${credit.profileUrl}/${repository.name}")
			return
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		scroll.onKey(keyCode)
	}

	private fun drawHeader(nvg: NanoVGManager, x: Float, y: Float, width: Float): Float {
		val palette = getInstance().getColorManager().getPalette()
		val centerX = x + width / 2f
		val fontColor = palette.getFontColor(ColorType.DARK).rgb

		drawCard(nvg, x, y, width, HEADER_HEIGHT)
		nvg.drawCenteredTextWithShadow(Icons.Shindo, centerX, y + 24f, fontColor, 5f, 30f, Fonts.ICONS)
		nvg.drawCenteredTextWithShadow(ShindoMeta.CLIENT_NAME + "Client", centerX, y + 50f, fontColor, 5f, 14f, Fonts.MEDIUM)
		nvg.drawCenteredText("${ShindoMeta.VERSION_NUMBER} (${ShindoMeta.VERSION_IDENTIFIER})", centerX, y + 65f, palette.getFontColor(ColorType.NORMAL), 8f, Fonts.REGULAR)

		return y + HEADER_HEIGHT
	}

	private fun drawSectionTitle(nvg: NanoVGManager, icon: String, title: String, x: Float, y: Float): Float {
		val colorManager = getInstance().getColorManager()

		nvg.drawIcon(icon, x + 2f, y, colorManager.getCurrentColor().getColor1(), 11f)
		nvg.drawText(title, x + 18f, y, colorManager.getPalette().getFontColor(ColorType.DARK), 11f, Fonts.SEMIBOLD)

		return y + 20f
	}

	private fun drawCredit(nvg: NanoVGManager, credit: Credit, x: Float, y: Float, width: Float, mouseX: Float, mouseY: Float): Float {
		val colorManager = getInstance().getColorManager()
		val palette = colorManager.getPalette()
		val accent = colorManager.getCurrentColor().getColor1()
		val fontColor = palette.getFontColor(ColorType.DARK)
		val secondaryColor = palette.getFontColor(ColorType.NORMAL)

		val textX = x + 30f
		val textWidth = width - 40f
		val bulletHeights = credit.bullets.map { max(10f, nvg.getTextBoxHeight(it, BULLET_SIZE, Fonts.REGULAR, textWidth)) }
		val buttonsHeight = layoutButtons(nvg, credit, x + CARD_PADDING, width - CARD_PADDING * 2)
		val bulletsTop = y + CARD_PADDING + AVATAR_SIZE + 8f
		val buttonsTop = bulletsTop + bulletHeights.sum() + BULLET_GAP * bulletHeights.size + 3f
		val height = buttonsTop + buttonsHeight + CARD_PADDING - y

		drawCard(nvg, x, y, width, height)
		drawAvatar(nvg, credit.author, x + CARD_PADDING, y + CARD_PADDING, AVATAR_SIZE, 6f, Lucide.User, 12f)

		val nameX = x + CARD_PADDING + AVATAR_SIZE + 8f
		val nameY = y + CARD_PADDING + (AVATAR_SIZE - NAME_SIZE) / 2f
		val nameWidth = nvg.getTextWidth(credit.author, NAME_SIZE, Fonts.SEMIBOLD)

		credit.authorBounds.set(nameX, y + CARD_PADDING, nameWidth + 14f, AVATAR_SIZE)
		val nameHovered = credit.authorBounds.contains(mouseX, mouseY)
		val nameColor = if (nameHovered) accent else fontColor

		nvg.drawText(credit.author, nameX, nameY, nameColor, NAME_SIZE, Fonts.SEMIBOLD)
		nvg.drawIcon(Lucide.ExternalLink, nameX + nameWidth + 5f, nameY + 1.5f, if (nameHovered) accent else secondaryColor, 8f)
		if (nameHovered) {
			nvg.drawRect(nameX, nameY + NAME_SIZE + 1f, nameWidth, 0.8f, accent)
		}

		var bulletY = bulletsTop
		credit.bullets.forEachIndexed { index, bullet ->
			nvg.drawCircle(x + CARD_PADDING + AVATAR_SIZE / 2f, bulletY + BULLET_SIZE / 2f, 1.5f, accent)
			nvg.drawTextBox(bullet, textX, bulletY, textWidth, secondaryColor, BULLET_SIZE, Fonts.REGULAR)
			bulletY += bulletHeights[index] + BULLET_GAP
		}

		for (repository in credit.repositories) {
			val bounds = repository.bounds.translate(0f, buttonsTop)
			repository.hover.setAnimation(if (bounds.contains(mouseX, mouseY)) 1f else 0f, 16)
			drawButton(nvg, repository, fontColor, accent)
		}

		return y + height
	}

	private fun drawStack(nvg: NanoVGManager, x: Float, y: Float, width: Float, mouseX: Float, mouseY: Float): Float {
		val itemX = x + 4f
		val itemWidth = width - 8f
		val itemsHeight = stack.sumOf { technologyHeight(nvg, it, itemWidth).toDouble() }.toFloat()
		val height = itemsHeight + STACK_GAP * (stack.size - 1) + CARD_PADDING * 2

		drawCard(nvg, x, y, width, height)

		var itemY = y + CARD_PADDING
		for (technology in stack) {
			itemY = drawTechnology(nvg, technology, itemX, itemY, itemWidth, mouseX, mouseY) + STACK_GAP
		}

		return y + height
	}

	private fun technologyHeight(nvg: NanoVGManager, technology: Technology, width: Float): Float =
		13f + max(10f, nvg.getTextBoxHeight(technology.description, BULLET_SIZE, Fonts.REGULAR, width - 24f))

	private fun drawTechnology(nvg: NanoVGManager, technology: Technology, x: Float, y: Float, width: Float, mouseX: Float, mouseY: Float): Float {
		val colorManager = getInstance().getColorManager()
		val palette = colorManager.getPalette()
		val accent = colorManager.getCurrentColor().getColor1()
		val secondaryColor = palette.getFontColor(ColorType.NORMAL)

		val textX = x + 18f
		val textWidth = width - 24f
		val height = technologyHeight(nvg, technology, width)

		technology.bounds.set(x, y, width, height)
		val hovered = technology.bounds.contains(mouseX, mouseY)
		val linkColor = if (hovered) accent else secondaryColor

		val iconX = x + width - 12f
		val repositoryWidth = nvg.getTextWidth(technology.repository, REPOSITORY_SIZE, Fonts.REGULAR)

		drawAvatar(nvg, technology.owner, x + 2f, y, STACK_AVATAR_SIZE, 2.5f, Lucide.Package, 7f)
		nvg.drawText(technology.name, textX, y, if (hovered) accent else palette.getFontColor(ColorType.DARK), STACK_NAME_SIZE, Fonts.SEMIBOLD)
		nvg.drawText(technology.repository, iconX - 4f - repositoryWidth, y + 1f, linkColor, REPOSITORY_SIZE, Fonts.REGULAR)
		nvg.drawIcon(Lucide.ExternalLink, iconX, y + 1f, linkColor, 8f)
		nvg.drawTextBox(technology.description, textX, y + 13f, textWidth, secondaryColor, BULLET_SIZE, Fonts.REGULAR)

		return y + height
	}

	private fun layoutButtons(nvg: NanoVGManager, credit: Credit, x: Float, width: Float): Float {
		var buttonX = x
		var buttonY = 0f

		for (repository in credit.repositories) {
			val buttonWidth = nvg.getTextWidth(repository.name, BUTTON_TEXT_SIZE, Fonts.MEDIUM) + 31f

			if (buttonX > x && buttonX + buttonWidth > x + width) {
				buttonX = x
				buttonY += BUTTON_HEIGHT + BUTTON_GAP
			}

			repository.bounds.set(buttonX, buttonY, buttonWidth, BUTTON_HEIGHT)
			buttonX += buttonWidth + BUTTON_GAP
		}

		return buttonY + BUTTON_HEIGHT
	}

	private fun drawButton(nvg: NanoVGManager, repository: Repository, fontColor: Color, accent: Color) {
		val palette = getInstance().getColorManager().getPalette()
		val bounds = repository.bounds
		val hover = repository.hover.value.coerceIn(0f, 1f)

		nvg.drawRoundedRect(bounds, 5f, ColorUtils.applyAlpha(palette.getBackgroundColor(ColorType.LIGHT), 160 + (hover * 95).toInt()))
		nvg.drawOutlineRoundedRect(bounds.x, bounds.y, bounds.width, bounds.height, 5f, 0.8f, ColorUtils.applyAlpha(accent, (hover * 220).toInt()))
		nvg.drawIcon(Lucide.FolderGit2, bounds.x + 8f, bounds.y + (bounds.height - 10f) / 2f, fontColor, 10f)
		nvg.drawText(repository.name, bounds.x + 23f, bounds.y + (bounds.height - BUTTON_TEXT_SIZE) / 2f, fontColor, BUTTON_TEXT_SIZE, Fonts.MEDIUM)
	}

	private fun drawAvatar(nvg: NanoVGManager, owner: String, x: Float, y: Float, size: Float, radius: Float, fallbackIcon: String, fallbackSize: Float) {
		val avatar = avatarFile(owner)

		if (avatar.isFile && nvg.getAssetManager().loadImage(nvg.getContext(), avatar)) {
			nvg.drawRoundedImage(avatar, x, y, size, size, radius)
			return
		}

		val palette = getInstance().getColorManager().getPalette()

		nvg.drawRoundedRect(x, y, size, size, radius, palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawCenteredIcon(fallbackIcon, x + size / 2f, y + size / 2f, palette.getFontColor(ColorType.NORMAL), fallbackSize)
	}

	private fun drawCard(nvg: NanoVGManager, x: Float, y: Float, width: Float, height: Float) {
		val palette = getInstance().getColorManager().getPalette()

		nvg.drawCardShell(x, y, width, height, 8f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
	}

	private fun avatarFile(owner: String): File = File(File(getInstance().getFileManager().getCacheDir(), "avatar"), "$owner.png")

	private fun loadAvatar(owner: String) {
		val file = avatarFile(owner)
		if (System.currentTimeMillis() - file.lastModified() < AVATAR_MAX_AGE_MS) return

		Multithreading.runAsync {
			file.parentFile.mkdirs()
			HttpUtils.downloadFile("https://github.com/$owner.png?size=96", file)
		}
	}

	private fun isInViewport(mouseY: Int): Boolean = mouseY >= getY() - VIEW_BLEED && mouseY < getY() + getHeight() + VIEW_BLEED

	private fun openLink(url: String) {
		runCatching { Desktop.getDesktop().browse(URI(url)) }
			.onFailure { ShindoLogger.error("Failed to open link: $url", it) }
	}

	private class Credit(val author: String, val bullets: List<String>, repositories: List<String>) {
		val profileUrl = "https://github.com/$author"
		val repositories = repositories.map { Repository(it) }
		val authorBounds = Rect()
	}

	private class Repository(val name: String) {
		val hover = SimpleAnimation()
		val bounds = Rect()
	}

	private class Technology(val name: String, val description: String, val repository: String) {
		val owner = repository.substringBefore('/')
		val bounds = Rect()
	}

	private companion object {
		const val VIEW_BLEED = 8f
		const val CARD_INSET = 2f
		const val CARD_PADDING = 10f
		const val CARD_GAP = 8f
		const val HEADER_HEIGHT = 78f
		const val AVATAR_SIZE = 24f
		const val NAME_SIZE = 11f
		const val BULLET_SIZE = 8.5f
		const val BULLET_GAP = 3f
		const val STACK_NAME_SIZE = 10f
		const val STACK_AVATAR_SIZE = 10f
		const val STACK_GAP = 9f
		const val REPOSITORY_SIZE = 7.5f
		const val BUTTON_HEIGHT = 18f
		const val BUTTON_GAP = 6f
		const val BUTTON_TEXT_SIZE = 8.5f
		const val AVATAR_MAX_AGE_MS = 7L * 24 * 60 * 60 * 1000
	}
}