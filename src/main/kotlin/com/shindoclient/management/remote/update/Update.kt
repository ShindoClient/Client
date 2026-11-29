package com.shindoclient.management.remote.update

import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.utils.Multithreading
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import java.lang.Exception

class Update {
    var updateLink: String? = ShindoMeta.API
        set(in) {
            field = `in`
        }
    var versionString: String? = "something is broken lmao"
        set(in) {
            field = `in`
        }
    var buildID: Int = 0
        set(in) {
            field = `in`
        }
    var discontinued: Boolean = false
        set(in) {
            field = `in`
        }

    var updateChangelog: UpdateChangelog? = null


    fun check() {
        try {
            Multithreading.runAsync(Runnable { this.checkUpdates() })
        } catch (ignored: Exception) {
        }
    }

    fun checkForUpdates() {
        val g: Shindo = Shindo.Companion.getInstance()
        if (ShindoMeta.VERSION_IDENTIFIER < this.buildID) {
            g.setUpdateNeeded(true)
            updateChangelog = UpdateChangelog(g)
        }
    }

    private fun checkUpdates() {
        val jsonObject: JsonObject? = readJson(ShindoMeta.API + "/data/meta/client.json", null)
        if (jsonObject != null) {
            this.updateLink = JsonUtils.getStringProperty(jsonObject, "updatelink", ShindoMeta.API)
            this.versionString = JsonUtils.getStringProperty(jsonObject, "latestversionstring", "something is broken lmao")
            this.buildID = JsonUtils.getIntProperty(jsonObject, "latestversion", 0)
            this.discontinued = JsonUtils.getBooleanProperty(jsonObject, "discontinued", false)
            checkForUpdates()
        }
    }
}
