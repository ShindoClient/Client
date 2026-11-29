package com.shindoclient.management.language

import com.shindoclient.logger.ShindoLogger
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.Exception
import java.nio.charset.StandardCharsets
import java.util.HashMap

class LanguageManager {
    private val translateMap = HashMap<String?, String?>()

    var currentLanguage: Language? = null
        set(currentLanguage) {
            field = currentLanguage
            this.loadMap(translateMap, currentLanguage!!.getId())

            for (text in TranslateText.entries) {
                if (translateMap.containsKey(text.getKey())) {
                    text.setText(translateMap.get(text.getKey()))
                }
            }
        }

    init {
        this.currentLanguage = Language.ENGLISHGB
    }

    private fun loadMap(map: HashMap<String?, String?>, language: String?) {
        try {
            BufferedReader(InputStreamReader(LanguageManager::class.java.getClassLoader()
                .getResourceAsStream("assets/minecraft/shindo/language/" + language + ".properties"), StandardCharsets.UTF_8)).use { reader ->
                var s: String?
                while ((reader.readLine().also { s = it }) != null) {
                    if (s != "" && !s!!.startsWith("#")) {
                        val args: Array<String?> = s.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

                        map.put(args[0], args[1])
                    }
                }
            }
        } catch (e: Exception) {
            ShindoLogger.error("Failed to load translate", e)
        }
    }
}
