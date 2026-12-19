package com.shindoclient.management.profile

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.color.Theme
import com.shindoclient.management.language.Language
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.profile.mainmenu.BackgroundManager
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList


class ProfileManager {
	private val profiles = CopyOnWriteArrayList<Profile>()
	private val backgroundManager = BackgroundManager()

	private val gson: Gson = GsonBuilder().create()
	private val prettyGson: Gson = GsonBuilder().setPrettyPrinting().create()

	init {
		loadProfiles(true)
	}

	fun loadProfiles(loadDefaultProfile: Boolean) {
		profiles.clear()
		var id = 0

		val files = Shindo.getInstance().getFileManager().getProfileDir().listFiles().orEmpty()

		for (f in files) {
			if (FileUtils.getExtension(f) != "json") continue

			if (f.name == "Default.json") {
				if (loadDefaultProfile) load(f)
				continue
			}

			try {

				val json = f.reader(Charsets.UTF_8).use { gson.fromJson(it, JsonObject::class.java) }
				val data = JsonUtils.getObjectProperty(json, "Profile Data")!!

				val serverIp = JsonUtils.getStringProperty(data, "Server", "")
				val icon = ProfileIcon.getIconById(JsonUtils.getIntProperty(data, "Icon", ProfileIcon.GRASS.getId()))
				val type = ProfileType.getTypeById(JsonUtils.getIntProperty(data, "Type", ProfileType.ALL.getId()))

				profiles.add(Profile(id++, serverIp, f, icon).also { it.setType(type) })
			} catch (e: Exception) {
				ShindoLogger.error("Failed to load profile", e)
			}
		}

		profiles.add(Profile(999, "", null, null))
	}

	@JvmOverloads
	fun save(
		file: File = File(Shindo.getInstance().getFileManager().getProfileDir(), "Default.json"),
		serverIp: String? = "",
		type: ProfileType = ProfileType.ALL,
		icon: ProfileIcon = ProfileIcon.GRASS,
	) {
		val instance = Shindo.getInstance()
		val modManager = instance.getModManager()
		val colorManager = instance.getColorManager()

		try {
			val jsonObject = JsonObject()
			val modJsonObject = JsonObject()

			jsonObject.add("Profile Data", JsonObject().apply {
				addProperty("Icon", icon.getId())
				addProperty("Type", type.getId())
				addProperty("Server", serverIp)
			})

			jsonObject.add("Appearance", JsonObject().apply {
				addProperty("Accent Color", colorManager.getCurrentColor().getName())
				addProperty("Theme", colorManager.getTheme().getId())
				addProperty("Background", backgroundManager.getCurrentBackground().getId())
				addProperty("Language", instance.getLanguageManager().getCurrentLanguage()!!.getId())
			})

			for (m in modManager.getMods()) {
				val mJsonObject = JsonObject()

				mJsonObject.addProperty("Toggle", m.isToggled())

				if (m is HUDMod) {
					mJsonObject.addProperty("X", m.getX())
					mJsonObject.addProperty("Y", m.getY())
					mJsonObject.addProperty("Width", m.getWidth())
					mJsonObject.addProperty("Height", m.getHeight())
					mJsonObject.addProperty("Scale", m.getScale())
				}

				modManager.getSettingsByMod(m)?.let { mJsonObject.add("Settings", SettingsSerializer.write(it)) }

				modJsonObject.add(m.getNameKey(), mJsonObject)
			}

			jsonObject.add("Mods", modJsonObject)
			jsonObject.add("Addons", instance.getAddonManager().writeProfile())

			file.writeText(prettyGson.toJson(jsonObject), Charsets.UTF_8)
		} catch (e: Exception) {
			ShindoLogger.error("Failed to save profile", e)
		}
	}

	fun load(file: File?) {
		if (file == null) return

		val instance = Shindo.getInstance()
		val modManager = instance.getModManager()
		val colorManager = instance.getColorManager()

		try {
			val jsonObject = file.reader(Charsets.UTF_8).use { gson.fromJson(it, JsonObject::class.java) }
			val appJsonObject = JsonUtils.getObjectProperty(jsonObject, "Appearance")!!
			val modJsonObject = JsonUtils.getObjectProperty(jsonObject, "Mods")!!

			colorManager.setCurrentColor(colorManager.getColorByName(JsonUtils.getStringProperty(appJsonObject, "Accent Color", "Teal Love")))
			colorManager.setTheme(Theme.getThemeById(JsonUtils.getIntProperty(appJsonObject, "Theme", Theme.LIGHT.getId())))
			backgroundManager.setCurrentBackground(backgroundManager.getBackgroundById(JsonUtils.getIntProperty(appJsonObject, "Background", 0)))
			instance.getLanguageManager().setCurrentLanguage(Language.getLanguageById(JsonUtils.getStringProperty(appJsonObject, "Language", Language.ENGLISHGB.getId())))

			for (m in modManager.getMods()) {
				val mJsonObject = JsonUtils.getObjectProperty(modJsonObject, m.getNameKey()) ?: continue

				m.setToggled(JsonUtils.getBooleanProperty(mJsonObject, "Toggle", false))

				if (m is HUDMod) {
					m.setX(JsonUtils.getIntProperty(mJsonObject, "X", 100))
					m.setY(JsonUtils.getIntProperty(mJsonObject, "Y", 100))
					m.setWidth(JsonUtils.getIntProperty(mJsonObject, "Width", 100))
					m.setHeight(JsonUtils.getIntProperty(mJsonObject, "Height", 100))
					m.setScale(JsonUtils.getFloatProperty(mJsonObject, "Scale", 1f))
				}

				val settings = modManager.getSettingsByMod(m) ?: continue
				val sJsonObject = JsonUtils.getObjectProperty(mJsonObject, "Settings") ?: continue
				SettingsSerializer.read(settings, sJsonObject)
			}

			instance.getAddonManager().readProfile(JsonUtils.getObjectProperty(jsonObject, "Addons"))
		} catch (e: Exception) {
			ShindoLogger.error("Failed to load profile", e)
		}
	}

	fun delete(profile: Profile) {
		profiles.remove(profile)
		profile.getJsonFile()!!.delete()
	}

	fun getBackgroundManager(): BackgroundManager {
		return backgroundManager
	}

	fun getProfiles(): CopyOnWriteArrayList<Profile> {
		return profiles
	}
}
