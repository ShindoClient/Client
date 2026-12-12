package com.shindoclient.management.remote.changelog

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.CopyOnWriteArrayList


class ChangelogManager {

	private val changelogs = CopyOnWriteArrayList<Changelog>()

	init {
		runAsync(Runnable { loadChangelog() })
	}

	private fun loadChangelog() {
		val jsonObject = readJson(ShindoMeta.API + "/changelogs/versions/" + ShindoMeta.VERSION_IDENTIFIER + ".json", null)

		if (jsonObject != null) {
			val jsonArray = JsonUtils.getArrayProperty(jsonObject, "changelogs")

			if (jsonArray != null) {
				val iterator = jsonArray.iterator()

				while (iterator.hasNext()) {
					val jsonElement = iterator.next()
					val gson = GsonBuilder().create()
					val changelogJsonObject = gson.fromJson(jsonElement, JsonObject::class.java)

					changelogs.add(Changelog(JsonUtils.getStringProperty(changelogJsonObject!!, "text", "null")!!, ChangelogType.getTypeById(JsonUtils.getIntProperty(changelogJsonObject, "type", 999))))
				}
			}
		}
	}

	fun getChangelogs(): CopyOnWriteArrayList<Changelog> {
		return changelogs
	}
}
