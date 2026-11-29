package com.shindoclient.management.remote.changelog

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.utils.Multithreading
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import java.util.concurrent.CopyOnWriteArrayList

class ChangelogManager {
    val changelogs: CopyOnWriteArrayList<Changelog?> = CopyOnWriteArrayList<Changelog?>()

    init {
        Multithreading.runAsync(Runnable { loadChangelog() })
    }

    private fun loadChangelog() {
        val jsonObject: JsonObject? = readJson(ShindoMeta.API + "/changelogs/versions/" + ShindoMeta.VERSION_IDENTIFIER + ".json", null)


        if (jsonObject != null) {
            val jsonArray = JsonUtils.getArrayProperty(jsonObject, "changelogs")

            if (jsonArray != null) {
                val iterator = jsonArray.iterator()

                while (iterator.hasNext()) {
                    val jsonElement = iterator.next()
                    val gson = Gson()
                    val changelogJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                    changelogs.add(Changelog(JsonUtils.getStringProperty(changelogJsonObject, "text", "null"),
                        ChangelogType.Companion.getTypeById(JsonUtils.getIntProperty(changelogJsonObject, "type", 999))))
                }
            }
        }
    }
}
