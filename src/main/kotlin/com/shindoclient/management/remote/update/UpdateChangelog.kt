package com.shindoclient.management.remote.update

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.utils.Multithreading
import com.shindoclient.ShindoMeta
import com.shindoclient.management.remote.changelog.Changelog
import com.shindoclient.management.remote.changelog.ChangelogType
import com.shindoclient.utils.JsonUtils
import java.util.concurrent.CopyOnWriteArrayList

class UpdateChangelog(instance: Shindo) {
    val changelogs: CopyOnWriteArrayList<Changelog?> = CopyOnWriteArrayList<Changelog?>()

    init {
        Multithreading.runAsync(Runnable { loadChangelog(instance) })
    }

    private fun loadChangelog(instance: Shindo) {
        val jsonObject: JsonObject? = readJson(ShindoMeta.API + "/changelogs/versions/" + instance.getUpdateInstance().updateBuildID + ".json", null)


        if (jsonObject != null) {
            val jsonArray = JsonUtils.getArrayProperty(jsonObject, "changelogs")

            if (jsonArray != null) {
                for (jsonElement in jsonArray) {
                    val gson = Gson()
                    val changelogJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                    changelogs.add(Changelog(JsonUtils.getStringProperty(changelogJsonObject, "text", "null"),
                        ChangelogType.Companion.getTypeById(JsonUtils.getIntProperty(changelogJsonObject, "type", 999))))
                }
            }
        }
    }
}
