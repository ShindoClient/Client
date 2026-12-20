package com.shindoclient.management.language

import com.shindoclient.logger.ShindoLogger
import com.shindoclient.logger.ShindoLogger.error
import com.shindoclient.management.mods.settings.impl.ComboSetting
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class LanguageManager {
	private val translateMap = HashMap<String, String>()
	private lateinit var currentLanguage: Language
	private var setting: ComboSetting? = null


	init {
		setCurrentLanguage(Language.ENGLISHGB)
	}

	private fun loadMap(map: HashMap<String, String>, language: String) {
		val path = "assets/minecraft/shindo/language/$language.properties"
		val stream = LanguageManager::class.java.getClassLoader().getResourceAsStream(path)
		if (stream == null) {
			error("Failed to find language file: $path")
			return
		}

		try {
			BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
				var s: String?
				var firstLine = true
				while ((reader.readLine().also { s = it }) != null) {
					if (firstLine) {
						firstLine = false
						if (s!!.isNotEmpty() && s[0] == '\uFEFF') {
							s = s.substring(1)
						}
					}

					val trimmed = s!!.trim { it <= ' ' }
					if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
						val args: Array<String> = s.split("=".toRegex(), limit = 2).toTypedArray()
						if (args.size == 2) {
							map[args[0].trim { it <= ' ' }] = args[1]
						}
					}
				}
			}
		} catch (e: Exception) {
			ShindoLogger.error("Failed to load translate", e)
		}
	}

	fun getCurrentLanguage(): Language {
		return currentLanguage
	}

	/**
	 * Binds a ComboSetting (whose options are Language entries) to this manager.
	 * The manager stays the source of truth: the setting follows the current language and changing the setting changes the language.
	 */
	fun bind(setting: ComboSetting) {
		this.setting = setting
		setting.setOption(setting.getOptionByNameKey(currentLanguage.getId()))
		setting.setOnChange { option ->
			setCurrentLanguage(Language.getLanguageById(option.getNameKey()))
		}
	}

	fun setCurrentLanguage(currentLanguage: Language) {
		if (::currentLanguage.isInitialized && this.currentLanguage == currentLanguage) {
			return
		}

		this.currentLanguage = currentLanguage
		this.translateMap.clear()
		this.loadMap(translateMap, currentLanguage.getId())

		for (text in TranslateText.entries) {
			if (translateMap.containsKey(text.getKey())) {
				text.setText(translateMap[text.getKey()])
			} else {
				text.setText("UNTRANSLATED")
			}
		}
	}
}
