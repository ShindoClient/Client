package com.shindoclient.management.remote.news

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.utils.Multithreading
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import java.util.concurrent.CopyOnWriteArrayList

class NewsManager {
    val news: CopyOnWriteArrayList<News?> = CopyOnWriteArrayList<News?>()

    init {
        Multithreading.runAsync(Runnable { this.loadNews() })
    }

    private fun loadNews() {
        val jsonObject: JsonObject? = readJson(ShindoMeta.API + "/data/news/news.json", null)

        if (jsonObject != null) {
            val jsonArray = JsonUtils.getArrayProperty(jsonObject, "news")

            if (jsonArray != null) {
                val iterator = jsonArray.iterator()

                while (iterator.hasNext()) {
                    val jsonElement = iterator.next()
                    val gson = Gson()
                    val changelogJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                    news.add(News(JsonUtils.getStringProperty(changelogJsonObject, "title", "null"), JsonUtils.getStringProperty(changelogJsonObject, "subtitle", "null"), JsonUtils.getStringProperty(changelogJsonObject, "body", "null")))
                }
            }
        }
    }
}
