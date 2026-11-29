package com.shindoclient.management.profile

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.mods.settings.impl.TextSetting
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.ImageSetting
import com.shindoclient.management.mods.settings.impl.SoundSetting
import com.shindoclient.management.color.Theme
import com.shindoclient.management.profile.mainmenu.BackgroundManager
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.language.Language
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.file.FileUtils
import java.awt.Color
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.lang.Exception
import java.util.concurrent.CopyOnWriteArrayList

class ProfileManager {
    val profiles: CopyOnWriteArrayList<Profile?> = CopyOnWriteArrayList<Profile?>()
    val backgroundManager: BackgroundManager

    init {
        backgroundManager = BackgroundManager()

        this.loadProfiles(true)
    }

    fun loadProfiles(loadDefaultProfile: Boolean) {
        try {
            val profileDir: File = Shindo.Companion.getInstance().getFileManager().getProfileDir()
            var id = 0

            profiles.clear()

            for (f in profileDir.listFiles()) {
                if (FileUtils.getExtension(f) == "json") {
                    if (f.getName() == "Default.json") {
                        if (loadDefaultProfile) {
                            load(f)
                        }
                    } else {
                        try {
                            FileReader(f).use { reader ->
                                var serverIp: String? = ""
                                var icon: ProfileIcon? = ProfileIcon.GRASS
                                var type: ProfileType? = ProfileType.ALL

                                val gson = Gson()
                                val jsonObject = gson.fromJson<JsonObject?>(reader, JsonObject::class.java)
                                val profileData = JsonUtils.getObjectProperty(jsonObject, "Profile Data")

                                serverIp = JsonUtils.getStringProperty(profileData, "Server", "")
                                icon = ProfileIcon.Companion.getIconById(JsonUtils.getIntProperty(profileData, "Icon", ProfileIcon.GRASS.getId()))
                                type = ProfileType.Companion.getTypeById(JsonUtils.getIntProperty(profileData, "Type", ProfileType.ALL.getId()))

                                val p = Profile(id, serverIp, f, icon)

                                p.setType(type)

                                profiles.add(p)
                                id++
                            }
                        } catch (e: Exception) {
                            ShindoLogger.error("Failed to load profile", e)
                        }
                    }
                }
            }
        } catch (ignored: Exception) {
        }
        profiles.add(Profile(999, "", null, null))
    }

    @JvmOverloads fun save(
        file: File = File(Shindo.Companion.getInstance().getFileManager().getProfileDir(), "Default.json"),
        serverIp: String? = "",
        type: ProfileType = ProfileType.ALL,
        icon: ProfileIcon = ProfileIcon.GRASS
    ) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val modManager = instance.getModManager()
        val colorManager = instance.getColorManager()

        try {
            FileWriter(file).use { writer ->
                val gson = Gson()
                val jsonObject = JsonObject()
                val appJsonObject = JsonObject()
                val modJsonObject = JsonObject()
                val profileData = JsonObject()

                profileData.addProperty("Icon", icon.getId())
                profileData.addProperty("Type", type.getId())
                profileData.addProperty("Server", serverIp)

                jsonObject.add("Profile Data", profileData)

                appJsonObject.addProperty("Accent Color", colorManager.getCurrentColor().getName())
                appJsonObject.addProperty("Theme", colorManager.getTheme().getId())
                appJsonObject.addProperty("Background", backgroundManager.getCurrentBackground().getId())
                appJsonObject.addProperty("Language", instance.getLanguageManager().getCurrentLanguage().getId())

                jsonObject.add("Appearance", appJsonObject)

                for (m in modManager.getMods()) {
                    val mJsonObject = JsonObject()

                    mJsonObject.addProperty("Toggle", m.isToggled())

                    if (m is HUDMod) {
                        val hMod = m

                        mJsonObject.addProperty("Toggle", hMod.isToggled())
                        mJsonObject.addProperty("X", hMod.getX())
                        mJsonObject.addProperty("Y", hMod.getY())
                        mJsonObject.addProperty("Width", hMod.getWidth())
                        mJsonObject.addProperty("Height", hMod.getHeight())
                        mJsonObject.addProperty("Scale", hMod.getScale())
                    }

                    modJsonObject.add(m.getNameKey(), mJsonObject)

                    if (modManager.getSettingsByMod(m) != null) {
                        val sJsonObject = JsonObject()

                        for (s in modManager.getSettingsByMod(m)) {
                            if (s is ColorSetting) {
                                val cSetting = s

                                sJsonObject.addProperty(s.getNameKey(), cSetting.getColor().getRGB())
                            }

                            if (s is BooleanSetting) {
                                val bSetting = s

                                sJsonObject.addProperty(s.getNameKey(), bSetting.isToggled())
                            }

                            if (s is ComboSetting) {
                                val cSetting = s

                                sJsonObject.addProperty(s.getNameKey(), cSetting.getOption().getNameKey())
                            }

                            if (s is NumberSetting) {
                                val nSetting = s

                                sJsonObject.addProperty(s.getNameKey(), nSetting.getValue())
                            }

                            if (s is TextSetting) {
                                val tSetting = s

                                sJsonObject.addProperty(s.getNameKey(), tSetting.getText())
                            }

                            if (s is KeybindSetting) {
                                val kSetting = s

                                sJsonObject.addProperty(s.getNameKey(), kSetting.getKeyCode())
                            }

                            if (s is ImageSetting) {
                                val iSetting = s

                                sJsonObject.addProperty(s.getNameKey(), if (iSetting.getImage() == null) "null" else iSetting.getImage().getName())
                            }

                            if (s is SoundSetting) {
                                val sSetting = s

                                sJsonObject.addProperty(s.getNameKey(), if (sSetting.getSound() == null) "null" else sSetting.getSound().getName())
                            }
                        }

                        mJsonObject.add("Settings", sJsonObject)
                    }
                }

                jsonObject.add("Mods", modJsonObject)
                gson.toJson(jsonObject, writer)
            }
        } catch (e: Exception) {
            ShindoLogger.error("Failed to save profile", e)
        }
    }

    fun load(file: File?) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val modManager = instance.getModManager()
        val colorManager = instance.getColorManager()
        val fileManager = instance.getFileManager()

        if (file == null) {
            return
        }

        try {
            FileReader(file).use { reader ->
                val gson = Gson()
                val jsonObject = gson.fromJson<JsonObject?>(reader, JsonObject::class.java)
                val appJsonObject = JsonUtils.getObjectProperty(jsonObject, "Appearance")
                val modJsonObject = JsonUtils.getObjectProperty(jsonObject, "Mods")

                colorManager.setCurrentColor(colorManager.getColorByName(JsonUtils.getStringProperty(appJsonObject, "Accent Color", "Teal Love")))
                colorManager.setTheme(Theme.Companion.getThemeById(JsonUtils.getIntProperty(appJsonObject, "Theme", Theme.LIGHT.getId())))
                backgroundManager.setCurrentBackground(backgroundManager.getBackgroundById(JsonUtils.getIntProperty(appJsonObject, "Background", 0)))
                instance.getLanguageManager()
                    .setCurrentLanguage(Language.Companion.getLanguageById(JsonUtils.getStringProperty(appJsonObject, "Language", Language.ENGLISHGB.getId())))
                for (m in modManager.getMods()) {
                    val mJsonObject = JsonUtils.getObjectProperty(modJsonObject, m.getNameKey())

                    if (mJsonObject != null) {
                        m.setToggled(JsonUtils.getBooleanProperty(mJsonObject, "Toggle", false))

                        if (m is HUDMod) {
                            val hMod = m

                            hMod.setX(JsonUtils.getIntProperty(mJsonObject, "X", 100))
                            hMod.setY(JsonUtils.getIntProperty(mJsonObject, "Y", 100))
                            hMod.setWidth(JsonUtils.getIntProperty(mJsonObject, "Width", 100))
                            hMod.setHeight(JsonUtils.getIntProperty(mJsonObject, "Height", 100))
                            hMod.setScale(JsonUtils.getFloatProperty(mJsonObject, "Scale", 1f))
                        }

                        if (modManager.getSettingsByMod(m) != null) {
                            val sJsonObject = JsonUtils.getObjectProperty(mJsonObject, "Settings")

                            if (sJsonObject != null) {
                                for (s in modManager.getSettingsByMod(m)) {
                                    if (s is ColorSetting) {
                                        val cSetting = s

                                        cSetting.setColor(ColorUtils.getColorByInt(JsonUtils.getIntProperty(sJsonObject, s.getNameKey(), Color.RED.getRGB())))
                                    }

                                    if (s is BooleanSetting) {
                                        val bSetting = s

                                        bSetting.setToggled(JsonUtils.getBooleanProperty(sJsonObject, s.getNameKey(), false))
                                    }

                                    if (s is ComboSetting) {
                                        val cSetting = s

                                        cSetting.setOption(cSetting.getOptionByNameKey(JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), cSetting.getDefaultOption()
                                            .getNameKey())))
                                    }

                                    if (s is NumberSetting) {
                                        val nSetting = s

                                        nSetting.setValue(JsonUtils.getDoubleProperty(sJsonObject, s.getNameKey(), nSetting.getDefaultValue()))
                                    }

                                    if (s is TextSetting) {
                                        val tSetting = s

                                        tSetting.setText(JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), tSetting.getDefaultText()))
                                    }

                                    if (s is KeybindSetting) {
                                        val kSetting = s

                                        kSetting.setKeyCode(JsonUtils.getIntProperty(sJsonObject, s.getNameKey(), kSetting.getDefaultKeyCode()))
                                    }

                                    if (s is ImageSetting) {
                                        val iSetting = s

                                        val cacheDir = File(fileManager.getCacheDir(), "custom-image")

                                        if (cacheDir.exists()) {
                                            val image = File(cacheDir, JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), null))

                                            if (image != null && image.exists()) {
                                                iSetting.setImage(image)
                                            }
                                        }
                                    }

                                    if (s is SoundSetting) {
                                        val sSetting = s

                                        val cacheDir = File(fileManager.getCacheDir(), "custom-sound")

                                        if (cacheDir.exists()) {
                                            val image = File(cacheDir, JsonUtils.getStringProperty(sJsonObject, s.getNameKey(), null))

                                            if (image != null && image.exists()) {
                                                sSetting.setSound(image)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            ShindoLogger.error("Failed to load profile", e)
        }
    }

    fun delete(profile: Profile) {
        profiles.remove(profile)
        profile.getJsonFile().delete()
    }
}
