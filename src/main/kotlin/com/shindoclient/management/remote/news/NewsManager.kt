package com.shindoclient.management.remote.news

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.CopyOnWriteArrayList


class NewsManager {
	private val news = CopyOnWriteArrayList<News>()

	init {
		runAsync(Runnable { this.loadNews() })
	}

	private fun loadNews() {
		val jsonObject = readJson(ShindoMeta.API + "/data/news/news.json", null)

		if (jsonObject != null) {
			val jsonArray = JsonUtils.getArrayProperty(jsonObject, "news")

			if (jsonArray != null) {
				val iterator = jsonArray.iterator()

				while (iterator.hasNext()) {
					val jsonElement = iterator.next()
					val gson = GsonBuilder().create()
					val changelogJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

					news.add(News(JsonUtils.getStringProperty(changelogJsonObject!!, "title", "null")!!, JsonUtils.getStringProperty(changelogJsonObject, "subtitle", "null")!!, JsonUtils.getStringProperty(changelogJsonObject, "body", "null")!!))
				}
			}
		}
	}

	fun getNews(): CopyOnWriteArrayList<News> {
		return news
	}
}
