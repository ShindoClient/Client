package com.shindoclient.management.remote.update

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.management.remote.changelog.Changelog
import com.shindoclient.management.remote.changelog.ChangelogType
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.CopyOnWriteArrayList


class UpdateChangelog {
    private val changelogs = CopyOnWriteArrayList<Changelog?>()

    constructor(instance: Shindo) {
        runAsync(Runnable { loadChangelog(instance) })
    }

    private fun loadChangelog(instance: Shindo) {
        val jsonObject = readJson(ShindoMeta.API + "/changelogs/versions/" + instance.getUpdate().getBuildID() + ".json", null)


        if (jsonObject != null) {
            val jsonArray = JsonUtils.getArrayProperty(jsonObject, "changelogs")

            if (jsonArray != null) {
                for (jsonElement in jsonArray) {
                    val gson = Gson()
                    val changelogJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                    changelogs.add(Changelog(JsonUtils.getStringProperty(changelogJsonObject!!, "text", "null"),
                        ChangelogType.getTypeById(JsonUtils.getIntProperty(changelogJsonObject, "type", 999))))
                }
            }
        }
    }

    fun getChangelogs(): CopyOnWriteArrayList<Changelog?> {
        return changelogs
    }
}
