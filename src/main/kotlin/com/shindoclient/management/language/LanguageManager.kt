package com.shindoclient.management.language

import com.shindoclient.logger.ShindoLogger
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

class LanguageManager {
    private val translateMap = HashMap<String?, String?>()
    private lateinit var currentLanguage: Language

    init {
        setCurrentLanguage(Language.ENGLISHGB)
    }

    private fun loadMap(map: HashMap<String?, String?>, language: String) {
        try {
            BufferedReader(InputStreamReader(LanguageManager::class.java.getClassLoader()
                .getResourceAsStream("assets/minecraft/shindo/language/" + language + ".properties"), StandardCharsets.UTF_8)).use { reader ->
                var s: String?
                while ((reader.readLine().also { s = it }) != null) {
                    if (s != "" && !s!!.startsWith("#")) {
                        val args: Array<String?> = s.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

                        map[args[0]] = args[1]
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

    fun setCurrentLanguage(currentLanguage: Language) {
        this.currentLanguage = currentLanguage
        this.loadMap(translateMap, currentLanguage.getId())

        for (text in TranslateText.entries) {
            if (translateMap.containsKey(text.getKey())) {
                text.setText(translateMap[text.getKey()])
            }
        }
    }
}
