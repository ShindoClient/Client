package com.shindoclient.management.remote.blacklists

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.shindoclient.utils.Multithreading
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import java.util.concurrent.CopyOnWriteArrayList

class BlacklistManager {
    val blacklist: CopyOnWriteArrayList<Server?> = CopyOnWriteArrayList<Server?>()

    init {
        check()
    }

    fun check() {
        Multithreading.runAsync(Runnable { this.loadBlacklists() })
    }

    private fun loadBlacklists() {
        val jsonObject: JsonObject? = readJson(ShindoMeta.API + "/data/servers/blacklist.json", null)

        if (jsonObject != null) {
            val jsonArray = JsonUtils.getArrayProperty(jsonObject, "blacklist")

            if (jsonArray != null) {
                for (jsonElement in jsonArray) {
                    val gson = Gson()
                    val serverJsonObject = gson.fromJson<JsonObject?>(jsonElement, JsonObject::class.java)

                    val serverIp = JsonUtils.getStringProperty(serverJsonObject, "serverip", "null")
                    val modsArray = JsonUtils.getArrayProperty(serverJsonObject, "mods")
                    val modsList = CopyOnWriteArrayList<String?>()

                    if (modsArray != null) {
                        for (modElement in modsArray) {
                            modsList.add(modElement.getAsString())
                        }
                    }

                    blacklist.add(Server(serverIp, modsList))
                }
            }
        }
    }
}
