package com.shindoclient.management.remote.update

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.net.URI


class Update {
	private var updateLink: String? = ShindoMeta.API
	private var updateVersionString: String? = "something is broken lmao"
	private var updateBuildID: Int = 0
	private var discontinued: Boolean = false

	var updateChangelog: UpdateChangelog? = null

	fun parseSafeHttpsUri(raw: String?): URI? {
		if (raw == null) {
			return null
		}
		val trimmed = raw.trim { it <= ' ' }
		if (trimmed.isEmpty()) {
			return null
		}
		try {
			val uri = URI(trimmed)
			if (!"https".equals(uri.scheme, ignoreCase = true)) {
				return null
			}
			val host = uri.host
			if (host == null || host.isEmpty() || uri.rawUserInfo != null) {
				return null
			}
			return uri
		} catch (e: java.lang.Exception) {
			return null
		}
	}

	fun setUpdateLink(`in`: String?) {
		val safe = parseSafeHttpsUri(`in`)
		this.updateLink = safe?.toString() ?: ShindoMeta.API
	}

	fun getUpdateLink(): String? {
		return updateLink
	}

	fun getSafeUpdateUri(): URI? {
		return parseSafeHttpsUri(this.updateLink)
	}

	fun setVersionString(`in`: String?) {
		this.updateVersionString = `in`
	}

	fun getVersionString(): String? {
		return updateVersionString
	}

	fun setBuildID(`in`: Int) {
		this.updateBuildID = `in`
	}

	fun getBuildID(): Int {
		return updateBuildID
	}

	fun setDiscontinued(`in`: Boolean) {
		this.discontinued = `in`
	}

	fun getDiscontinued(): Boolean {
		return discontinued
	}


	fun check() {
		try {
			runAsync(Runnable { this.checkUpdates() })
		} catch (ignored: Exception) {
		}
	}

	fun checkForUpdates() {
		val g = getInstance()
		if (ShindoMeta.VERSION_IDENTIFIER < this.updateBuildID) {
			g.setUpdateNeeded(true)
			updateChangelog = UpdateChangelog(g)
		}
	}

	private fun checkUpdates() {
		val jsonObject = readJson(ShindoMeta.API + "/data/meta/client.json", null)
		jsonObject?.let {
			setUpdateLink(JsonUtils.getStringProperty(jsonObject, "updatelink", ShindoMeta.API))
			setVersionString(JsonUtils.getStringProperty(jsonObject, "latestversionstring", "something is broken lmao"))
			setBuildID(JsonUtils.getIntProperty(jsonObject, "latestversion", 0))
			setDiscontinued(JsonUtils.getBooleanProperty(jsonObject, "discontinued", false))
			checkForUpdates()
		}
	}
}
