package com.shindoclient.management.remote.blacklists

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.CopyOnWriteArrayList


class BlacklistManager {

	private val blacklist: CopyOnWriteArrayList<Server> = CopyOnWriteArrayList()

	init {
		check()
	}

	fun check() {
		runAsync(Runnable { this.loadBlacklists() })
	}

	private fun loadBlacklists() {
		val jsonObject = readJson(ShindoMeta.API + "/data/servers/blacklist.json", null) ?: return

		val jsonArray = JsonUtils.getArrayProperty(jsonObject, "blacklist")
		for (jsonElement in jsonArray) {
			val gson = GsonBuilder().create()
			val serverJsonObject = gson.fromJson(jsonElement, JsonObject::class.java)

			val serverIp = JsonUtils.getStringProperty(serverJsonObject, "serverip", "null")
			val modsArray = JsonUtils.getArrayProperty(serverJsonObject, "mods")
			val modsList = CopyOnWriteArrayList<String>()

			modsArray.forEach { modElement -> modsList.add(modElement.asString) }
			blacklist.add(Server(serverIp!!, modsList))
		}

	}

	fun getBlacklist(): CopyOnWriteArrayList<Server> {
		return blacklist
	}
}
