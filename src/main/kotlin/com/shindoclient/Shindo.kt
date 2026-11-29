package com.shindoclient

import com.shindoclient.events.EventManager
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.injection.mixin.ShindoTweaker
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.cape.CapeManager
import com.shindoclient.management.color.ColorManager
import com.shindoclient.management.command.CommandManager
import com.shindoclient.management.file.FileManager
import com.shindoclient.management.language.LanguageManager
import com.shindoclient.management.mods.ModManager
import com.shindoclient.management.mods.RestrictedMod
import com.shindoclient.management.mods.impl.InternalSettingsMod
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
    private lateinit var capeManager: CapeManager
    private lateinit var colorManager: ColorManager
    private lateinit var profileManager: ProfileManager
    private lateinit var commandManager: CommandManager
    private lateinit var screenshotManager: ScreenshotManager
    private lateinit var notificationManager: NotificationManager
    private lateinit var securityFeatureManager: SecurityFeatureManager
    private lateinit var quickPlayManager: QuickPlayManager
    private lateinit var changelogManager: ChangelogManager
    private lateinit var newsManager: NewsManager
    private lateinit var discordStats: DiscordStats
    private lateinit var waypointManager: WaypointManager
    private lateinit var clickEffects: ClickEffects
    private lateinit var blacklistManager: BlacklistManager
    private lateinit var restrictedMod: RestrictedMod

    private lateinit var modMenu: GuiModMenu
    private lateinit var mainMenu: GuiGlideMainMenu
    private lateinit var firstLoginFile: File
    private lateinit var updateInstance: Update

    private lateinit var nanoVGManager: NanoVGManager

    private var launchTime: Long = 0

    fun start() {
        try {
            OptifineUtils.disableFastRender()
            this.removeOptifineZoom()
        } catch (ignored: Exception) { }
        blacklistManager = BlacklistManager()
        restrictedMod = RestrictedMod()
        try {
            restrictedMod.shouldCheck = !System.getProperty("com.shindoclient.blacklistchecks", "true").equals("false", ignoreCase = true)
        } catch (ignored: Exception) {
        }
        fileManager = FileManager()
        firstLoginFile = File(fileManager.cacheDir, "first.tmp")
        languageManager = LanguageManager()
        eventManager = EventManager()
        modManager = ModManager()
        modManager.init()
        capeManager = CapeManager()
        colorManager = ColorManager()
        profileManager = ProfileManager()

        modMenu = GuiModMenu()
        mainMenu = GuiGlideMainMenu()
        launchTime = System.currentTimeMillis()

        commandManager = CommandManager()
        screenshotManager = ScreenshotManager()
        notificationManager = NotificationManager()
        securityFeatureManager = SecurityFeatureManager()
        quickPlayManager = QuickPlayManager()
        changelogManager = ChangelogManager()
        newsManager = NewsManager()
        discordStats = DiscordStats()
        discordStats.check()
        this.updateInstance = Update()
        updateInstance.check()
        waypointManager = WaypointManager()

        eventManager.register(EntityProjection.getInstance())
        eventManager.register(ShindoHandler())

        InternalSettingsMod.getInstance().setToggled(true)
        clickEffects = ClickEffects()
        mc.updateDisplay()
    }

    fun stop() {
        nanoVGManager.destroy()
        profileManager.save()
        Sound.play("shindo/audio/close.wav", true)
    }

    private fun removeOptifineZoom() {
        if (ShindoTweaker.hasOptifine) {
            try {
                this.unregisterKeybind((GameSettings::class.java.getField("ofKeyBindZoom").get(mc.gameSettings) as net.minecraft.client.settings.KeyBinding?)!!)
            } catch (e: Exception) {
                ShindoLogger.error("Failed to unregister zoom key", e)
            }
        }
    }

    private fun unregisterKeybind(key: KeyBinding) {
        if (listOf<KeyBinding?>(*mc.gameSettings.keyBindings).contains(key)) {
            mc.gameSettings.keyBindings = ArrayUtils.remove<KeyBinding?>(mc.gameSettings.keyBindings, listOf<KeyBinding?>(*mc.gameSettings.keyBindings)
                .indexOf(key))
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

    fun getModMenu() = modMenu

    fun getMainMenu() = mainMenu

    fun getFileManager(): FileManager = fileManager

    fun getLanguageManager(): LanguageManager = languageManager

    fun getEventManager(): EventManager = eventManager

    fun getDiscordStats(): DiscordStats = discordStats

    fun getProfileManager(): ProfileManager = profileManager

    fun getCapeManager(): CapeManager = capeManager

    fun getColorManager(): ColorManager = colorManager

    fun getModManager(): ModManager = modManager

    fun getRestrictedMod(): RestrictedMod = restrictedMod

    fun getBlacklistManager(): BlacklistManager = blacklistManager

    fun getNotificationManager(): NotificationManager = notificationManager

    fun getWaypointManager(): WaypointManager = waypointManager

    fun getQuickPlayManager(): QuickPlayManager = quickPlayManager

    fun getClickEffects(): ClickEffects = clickEffects

    fun getSecurityFeatureManager(): SecurityFeatureManager = securityFeatureManager

    fun getScreenshotManager(): ScreenshotManager = screenshotManager

    fun getCommandManager(): CommandManager = commandManager

    fun getChangelogManager(): ChangelogManager = changelogManager

    fun getNewsManager(): NewsManager = newsManager

    fun getUpdate(): Update = updateInstance


    fun isUpdateNeeded(): Boolean = updateNeeded

    fun setUpdateNeeded(updateNeeded: Boolean) {
        this.updateNeeded = updateNeeded
    }

    fun hasStarted(): Boolean = started
}
