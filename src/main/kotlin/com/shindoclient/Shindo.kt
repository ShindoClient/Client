package com.shindoclient;

import java.io.File;
import java.util.Arrays;

import com.shindoclient.gui.mainmenu.GuiGlideMainMenu;
import com.shindoclient.gui.modmenu.GuiModMenu;
import com.shindoclient.management.mods.RestrictedMod;
import com.shindoclient.management.remote.blacklists.BlacklistManager;
import com.shindoclient.management.remote.discord.DiscordStats;
import com.shindoclient.management.remote.news.NewsManager;
import com.shindoclient.management.remote.update.Update;
import com.shindoclient.ui.ClickEffects;
import com.shindoclient.utils.Sound;
import com.shindoclient.utils.render.EntityProjection;
import org.apache.commons.lang3.ArrayUtils;

import com.shindoclient.injection.mixin.ShindoTweaker;
import com.shindoclient.logger.GlideLogger;
import com.shindoclient.management.cape.CapeManager;
import com.shindoclient.management.remote.changelog.ChangelogManager;
import com.shindoclient.management.color.ColorManager;
import com.shindoclient.management.command.CommandManager;
import com.shindoclient.events.EventManager;
import com.shindoclient.management.file.FileManager;
import com.shindoclient.management.language.LanguageManager;
import com.shindoclient.management.mods.ModManager;
import com.shindoclient.management.mods.impl.InternalSettingsMod;
import com.shindoclient.management.nanovg.NanoVGManager;
import com.shindoclient.management.notification.NotificationManager;
import com.shindoclient.management.profile.ProfileManager;
import com.shindoclient.management.quickplay.QuickPlayManager;
import com.shindoclient.management.screenshot.ScreenshotManager;
import com.shindoclient.management.security.SecurityFeatureManager;
import com.shindoclient.management.waypoint.WaypointManager;
import com.shindoclient.utils.OptifineUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

public class Shindo {

	private static Shindo instance = new Shindo();
	private Minecraft mc = Minecraft.getMinecraft();
	private boolean updateNeeded;
    public boolean started = false;
	
	private NanoVGManager nanoVGManager;
	private FileManager fileManager;
	private LanguageManager languageManager;
	private EventManager eventManager;
	private ModManager modManager;
	private CapeManager capeManager;
	private ColorManager colorManager;
	private ProfileManager profileManager;
	private CommandManager commandManager;
	private ScreenshotManager screenshotManager;
	private NotificationManager notificationManager;
	private SecurityFeatureManager securityFeatureManager;
	private QuickPlayManager quickPlayManager;
	private ChangelogManager changelogManager;
	private NewsManager newsManager;
	private DiscordStats discordStats;
    private WaypointManager waypointManager;
	private GuiModMenu modMenu;
	private GuiGlideMainMenu mainMenu;
	private long launchTime;
	private File firstLoginFile;
	private Update update;
	private ClickEffects clickEffects;
	private BlacklistManager blacklistManager;
	private RestrictedMod restrictedMod;
	
	public void start() {
		try {
			OptifineUtils.disableFastRender();
			this.removeOptifineZoom();
		} catch(Exception ignored) {}
		blacklistManager = new BlacklistManager();
		restrictedMod = new RestrictedMod();
		try {
			restrictedMod.shouldCheck = !System.getProperty("me.eldodebug.shindo.glideclient.blacklistchecks", "true").equalsIgnoreCase("false");
		} catch (Exception ignored) {}
		fileManager = new FileManager();
		firstLoginFile = new File(fileManager.getCacheDir(), "first.tmp");
		languageManager = new LanguageManager();
		eventManager = new EventManager();
		modManager = new ModManager();
		
		modManager.init();
		
		capeManager = new CapeManager();
		colorManager = new ColorManager();
		profileManager = new ProfileManager();

		modMenu = new GuiModMenu();
		mainMenu = new GuiGlideMainMenu();
		launchTime = System.currentTimeMillis();

		commandManager = new CommandManager();
		screenshotManager = new ScreenshotManager();
		notificationManager = new NotificationManager();
		securityFeatureManager = new SecurityFeatureManager();
		quickPlayManager = new QuickPlayManager();
		changelogManager = new ChangelogManager();
		newsManager = new NewsManager();
		discordStats = new DiscordStats();
		discordStats.check();
		update = new Update();
		update.check();
		waypointManager = new WaypointManager();

		eventManager.register(EntityProjection.getInstance());
		eventManager.register(new ShindoHandler());

		InternalSettingsMod.getInstance().setToggled(true);
		clickEffects = new ClickEffects();
		mc.updateDisplay();
	}
	
	public void stop() {
		nanoVGManager.destroy();
		profileManager.save();
		Sound.play("shindo/audio/close.wav", true);
	}
	
	private void removeOptifineZoom() {
		if(ShindoTweaker.hasOptifine) {
			try {
				this.unregisterKeybind((KeyBinding) GameSettings.class.getField("ofKeyBindZoom").get(mc.gameSettings));
			} catch(Exception e) {
				GlideLogger.error("Failed to unregister zoom key", e);
			}
		}
	}
	
    private void unregisterKeybind(KeyBinding key) {
        if (Arrays.asList(mc.gameSettings.keyBindings).contains(key)) {
            mc.gameSettings.keyBindings = ArrayUtils.remove(mc.gameSettings.keyBindings, Arrays.asList(mc.gameSettings.keyBindings).indexOf(key));
            key.setKeyCode(0);
        }
    }
    
	public static Shindo getInstance() {
		return instance;
	}

	public FileManager getFileManager() {
		return fileManager;
	}

	public ModManager getModManager() {
		return modManager;
	}

	public LanguageManager getLanguageManager() {
		return languageManager;
	}

	public EventManager getEventManager() {
		return eventManager;
	}

	public NanoVGManager getNanoVGManager() {
		return nanoVGManager;
	}

	public ColorManager getColorManager() {
		return colorManager;
	}

	public ProfileManager getProfileManager() {
		return profileManager;
	}

	public CapeManager getCapeManager() {
		return capeManager;
	}

	public CommandManager getCommandManager() {
		return commandManager;
	}

	public ScreenshotManager getScreenshotManager() {
		return screenshotManager;
	}

	public void setNanoVGManager(NanoVGManager nanoVGManager) {
		this.nanoVGManager = nanoVGManager;
	}

	public NotificationManager getNotificationManager() {
		return notificationManager;
	}

	public SecurityFeatureManager getSecurityFeatureManager() {
		return securityFeatureManager;
	}

	public QuickPlayManager getQuickPlayManager() {
		return quickPlayManager;
	}

	public ChangelogManager getChangelogManager() {
		return changelogManager;
	}
	public NewsManager getNewsManager() { return newsManager; }

	public DiscordStats getDiscordStats() {
		return discordStats;
	}

	public WaypointManager getWaypointManager() {
		return waypointManager;
	}

	public GuiModMenu getModMenu() {
		return modMenu;
	}

	public GuiGlideMainMenu getMainMenu() {
		return mainMenu;
	}

	public long getLaunchTime() {
		return launchTime;
	}

	public void createFirstLoginFile() {
		Shindo.getInstance().getFileManager().createFile(firstLoginFile);
	}

	public boolean isFirstLogin() {return !firstLoginFile.exists();}

	public Update getUpdateInstance(){
		return update;
	}

	public void setUpdateNeeded(boolean in) {updateNeeded = in;}
	public boolean getUpdateNeeded() {return updateNeeded;}

	public ClickEffects getClickEffects() {return clickEffects;}

	public BlacklistManager getBlacklistManager() { return blacklistManager; }
	public RestrictedMod getRestrictedMod() { return restrictedMod; }
}
