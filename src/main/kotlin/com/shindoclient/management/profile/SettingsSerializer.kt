package com.shindoclient.management.profile

import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.impl.*
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.JsonUtils
import java.io.File

/** Converts setting values to and from the JSON of a profile. */
object SettingsSerializer {

	fun write(settings: List<Setting>): JsonObject {
		val json = JsonObject()

		for (s in settings) {
			if (!s.isSaved()) {
				continue
			}

			val key = s.getNameKey()

			when (s) {
				is ColorSetting -> json.addProperty(key, s.getColor().rgb)
				is BooleanSetting -> json.addProperty(key, s.isToggled())
				is ComboSetting -> json.addProperty(key, s.getOption().getNameKey())
				is NumberSetting -> json.addProperty(key, s.getValue())
				is TextSetting -> json.addProperty(key, s.getText())
				is CellGridSetting -> json.addProperty(key, s.getPattern())
				is KeybindSetting -> json.addProperty(key, s.getKeyCode())
				is ImageSetting -> json.addProperty(key, s.getImage()?.name ?: "null")
				is SoundSetting -> json.addProperty(key, s.getSound()?.name ?: "null")
			}
		}

		return json
	}

	fun read(settings: List<Setting>, json: JsonObject) {
		for (s in settings) {
			if (!s.isSaved()) {
				continue
			}
			
			val key = s.getNameKey()

			when (s) {
				is ColorSetting -> s.setColor(ColorUtils.getColorByInt(JsonUtils.getIntProperty(json, key, s.getDefaultColor().rgb)))
				is BooleanSetting -> s.setToggled(JsonUtils.getBooleanProperty(json, key, s.isDefaultValue()))
				is ComboSetting -> s.setOption(s.getOptionByNameKey(JsonUtils.getStringProperty(json, key, s.getDefaultOption().getNameKey())))
				is NumberSetting -> s.setValue(JsonUtils.getDoubleProperty(json, key, s.getDefaultValue()))
				is TextSetting -> s.setText(JsonUtils.getStringProperty(json, key, s.getDefaultText())!!)
				is CellGridSetting -> s.setPattern(JsonUtils.getStringProperty(json, key, s.getDefaultPattern())!!)
				is KeybindSetting -> s.setKeyCode(JsonUtils.getIntProperty(json, key, s.getDefaultKeyCode()))
				is ImageSetting -> loadCachedFile("custom-image", json, key)?.let { s.setImage(it) }
				is SoundSetting -> loadCachedFile("custom-sound", json, key)?.let { s.setSound(it) }
			}
		}
	}

	private fun loadCachedFile(folder: String, json: JsonObject, key: String): File? {
		val cacheDir = File(Shindo.getInstance().getFileManager().getCacheDir(), folder)
		val fileName = JsonUtils.getStringProperty(json, key, null)
		if (!cacheDir.exists() && !fileName.isNullOrEmpty() &&!fileName.contains("/") && !fileName.contains("\\") && !fileName.contains("..")) {
			val file = File(cacheDir, fileName)
			if (file.toPath().toAbsolutePath().normalize().startsWith(cacheDir.toPath().toAbsolutePath().normalize()) && file.isFile()) {
				return file
			}
		}

		return null
	}
}
