package com.shindoclient

import com.shindoclient.events.EventManager
import com.shindoclient.gui.mainmenu.GuiShindoMainMenu
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.injection.mixin.ShindoTweaker
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.addon.AddonManager
import com.shindoclient.management.cape.CapeManager
import com.shindoclient.management.color.ColorManager
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.language.LanguageManager
import com.shindoclient.management.mods.ModManager
import com.shindoclient.management.mods.RestrictedMod
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.music.MusicManager
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.notification.NotificationManager
import com.shindoclient.management.profile.ProfileManager
import com.shindoclient.management.quickplay.QuickPlayManager
import com.shindoclient.management.remote.blacklists.BlacklistManager
import com.shindoclient.management.remote.changelog.ChangelogManager
import com.shindoclient.management.remote.discord.DiscordStats
import com.shindoclient.management.remote.news.NewsManager
import com.shindoclient.management.remote.update.Update
import com.shindoclient.management.screenshot.ScreenshotManager
import com.shindoclient.management.security.SecurityFeatureManager
import com.shindoclient.management.waypoint.WaypointManager
import com.shindoclient.ui.ClickEffects
import com.shindoclient.utils.OptifineUtils
import com.shindoclient.utils.Sound
import com.shindoclient.utils.WebPInitializer
import com.shindoclient.utils.render.EntityProjection
import net.minecraft.client.Minecraft
import net.minecraft.client.settings.GameSettings
import net.minecraft.client.settings.KeyBinding
import org.apache.commons.lang3.ArrayUtils
import java.io.File

class Shindo {
	private val mc: Minecraft = Minecraft.getMinecraft()

	private var started: Boolean = false
	private var updateNeeded: Boolean = false

	private lateinit var fileManager: FileManager
	private lateinit var languageManager: LanguageManager
	private lateinit var eventManager: EventManager
	private lateinit var modManager: ModManager
	private lateinit var addonManager: AddonManager
	private lateinit var capeManager: CapeManager
	private lateinit var colorManager: ColorManager
	private lateinit var profileManager: ProfileManager
	private lateinit var screenshotManager: ScreenshotManager
	private lateinit var notificationManager: NotificationManager
	private lateinit var securityFeatureManager: SecurityFeatureManager
	private lateinit var quickPlayManager: QuickPlayManager
	private lateinit var changelogManager: ChangelogManager
	private lateinit var newsManager: NewsManager
	private lateinit var discordStats: DiscordStats
	private lateinit var waypointManager: WaypointManager
	private lateinit var musicManager: MusicManager
	private lateinit var clickEffects: ClickEffects
	private lateinit var blacklistManager: BlacklistManager
	private lateinit var restrictedMod: RestrictedMod

	private lateinit var modMenu: GuiModMenu
	private lateinit var mainMenu: GuiShindoMainMenu
	private lateinit var firstLoginFile: File
	private lateinit var updateInstance: Update

	private lateinit var nanoVGManager: NanoVGManager

	private var launchTime: Long = 0

	fun init() {
		WebPInitializer.initialize()
	}

	fun start() {
		try {
			OptifineUtils.disableFastRender()
			this.removeOptifineZoom()
		} catch (_: Exception) {
		}
		blacklistManager = BlacklistManager()
		restrictedMod = RestrictedMod()
		try {
			restrictedMod.shouldCheck = !System.getProperty("com.shindoclient.blacklistchecks", "true").equals("false", ignoreCase = true)
		} catch (_: Exception) {
		}
		fileManager = FileManager()
		firstLoginFile = File(fileManager.getCacheDir(), "first.tmp")
		languageManager = LanguageManager()
		eventManager = EventManager()
		modManager = ModManager()
		modManager.init()
		notificationManager = NotificationManager()
		addonManager = AddonManager()
		addonManager.loadAll()
		capeManager = CapeManager()
		colorManager = ColorManager()
		profileManager = ProfileManager()

		modMenu = GuiModMenu()
		mainMenu = GuiShindoMainMenu()
		launchTime = System.currentTimeMillis()

		screenshotManager = ScreenshotManager()
		securityFeatureManager = SecurityFeatureManager()
		quickPlayManager = QuickPlayManager()
		changelogManager = ChangelogManager()
		newsManager = NewsManager()
		discordStats = DiscordStats()
		discordStats.check()
		this.updateInstance = Update()
		updateInstance.check()
		waypointManager = WaypointManager()
		musicManager = MusicManager()

		eventManager.register(EntityProjection.getInstance())
		eventManager.register(ShindoHandler())

		InternalSettingsMod.getInstance().setToggled(true)
		clickEffects = ClickEffects()
		mc.updateDisplay()
	}

	fun stop() {
		addonManager.shutdown()
		nanoVGManager.destroy()
		profileManager.save()
		Sound.play("shindo/audio/close.wav", true)
	}

	private fun removeOptifineZoom() {
		if (ShindoTweaker.hasOptifine) {
			try {
				this.unregisterKeybind((GameSettings::class.java.getField("ofKeyBindZoom").get(mc.gameSettings) as KeyBinding?)!!)
			} catch (e: Exception) {
				ShindoLogger.error("Failed to unregister zoom key", e)
			}
		}
	}

	private fun unregisterKeybind(key: KeyBinding) {
		if (listOf<KeyBinding?>(*mc.gameSettings.keyBindings).contains(key)) {
			mc.gameSettings.keyBindings = ArrayUtils.remove<KeyBinding?>(mc.gameSettings.keyBindings, listOf<KeyBinding?>(*mc.gameSettings.keyBindings).indexOf(key))
			key.keyCode = 0
		}
	}

	fun createFirstLoginFile() {
		fileManager.createFile(firstLoginFile)
	}

	val isFirstLogin: Boolean
		get() = !firstLoginFile.exists()

	companion object {
		private val instance: Shindo = Shindo()

		@JvmStatic
		fun getInstance(): Shindo = instance
	}

	fun getNanoVGManager(): NanoVGManager = nanoVGManager

	fun setNanoVGManager(nvg: NanoVGManager) {
		nanoVGManager = nvg
	}

	fun getModMenu(): GuiModMenu = modMenu

	fun getMainMenu(): GuiShindoMainMenu = mainMenu

	fun getFileManager(): FileManager = fileManager

	fun getLanguageManager(): LanguageManager = languageManager

	fun getEventManager(): EventManager = eventManager

	fun getDiscordStats(): DiscordStats = discordStats

	fun getProfileManager(): ProfileManager = profileManager

	fun getCapeManager(): CapeManager = capeManager

	fun getColorManager(): ColorManager = colorManager

	fun getModManager(): ModManager = modManager

	fun getAddonManager(): AddonManager = addonManager

	fun getRestrictedMod(): RestrictedMod = restrictedMod

	fun getBlacklistManager(): BlacklistManager = blacklistManager

	fun getNotificationManager(): NotificationManager = notificationManager

	fun getWaypointManager(): WaypointManager = waypointManager

	fun getMusicManager(): MusicManager = musicManager

	fun getQuickPlayManager(): QuickPlayManager = quickPlayManager

	fun getClickEffects(): ClickEffects = clickEffects

	fun getSecurityFeatureManager(): SecurityFeatureManager = securityFeatureManager

	fun getScreenshotManager(): ScreenshotManager = screenshotManager

	fun getChangelogManager(): ChangelogManager = changelogManager

	fun getNewsManager(): NewsManager = newsManager

	fun getUpdate(): Update = updateInstance

	fun isUpdateNeeded(): Boolean = updateNeeded

	fun setUpdateNeeded(updateNeeded: Boolean) {
		this.updateNeeded = updateNeeded
	}

	fun getLaunchTime(): Long {
		return launchTime
	}

	fun isStarted(): Boolean {
		return started
	}

	fun setStarted(started: Boolean) {
		this.started = started
	}
}
