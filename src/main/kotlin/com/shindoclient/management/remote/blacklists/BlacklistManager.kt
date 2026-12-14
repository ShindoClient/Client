package com.shindoclient.management.remote.blacklists

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils.getArrayProperty
import com.shindoclient.utils.JsonUtils.getStringProperty
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.ServerUtils
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.Volatile


class BlacklistManager {

	private val REFRESH_TTL_MS = 5L * 60L * 1000L
	@Volatile private var blacklist = CopyOnWriteArrayList<Server>()
	@Volatile private var lastFetchTime = 0L

	init {
		check()
	}

	fun check() {
		val now = System.currentTimeMillis()
		if (lastFetchTime != 0L && (now - lastFetchTime) < REFRESH_TTL_MS) {
			return
		}
		lastFetchTime = now
		runAsync(Runnable { this.loadBlacklists() })
	}

	private fun loadBlacklists() {
		val jsonObject = readJson(ShindoMeta.API + "/data/servers/blacklist.json", null)

		if (jsonObject != null) {
			val jsonArray = getArrayProperty(jsonObject, "blacklist")

			if (jsonArray != null) {
				val freshList = CopyOnWriteArrayList<Server>()
				val gson = GsonBuilder().create()

				for (jsonElement in jsonArray) {
					val serverJsonObject = gson.fromJson(jsonElement, JsonObject::class.java) ?: continue

					val serverIp: String = ServerUtils.normalizeHost(getStringProperty(serverJsonObject, "serverip", ""))
					if (serverIp.isEmpty() || "null" == serverIp) {
						continue
					}

					val modsArray = getArrayProperty(serverJsonObject, "mods")
					val modsList = CopyOnWriteArrayList<String>()

					if (modsArray != null) {
						for (modElement in modsArray) {
							if (modElement != null && !modElement.isJsonNull) {
								modsList.add(modElement.asString)
							}
						}
					}

					freshList.add(Server(serverIp, modsList))
				}

				this.blacklist = freshList
			}
		}
	}

	fun getBlacklist(): CopyOnWriteArrayList<Server> {
		return blacklist
	}
}
