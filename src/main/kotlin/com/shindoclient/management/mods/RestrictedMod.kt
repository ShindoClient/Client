package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.notification.NotificationType
import com.shindoclient.management.remote.blacklists.BlacklistManager
import com.shindoclient.utils.ServerUtils
import com.shindoclient.utils.ServerUtils.getServerIP
import com.shindoclient.utils.ServerUtils.isJoinServer

class RestrictedMod {
	var currentServerIP: String? = ""
	var shouldCheck: Boolean = true

	var blm: BlacklistManager = getInstance().getBlacklistManager()

	fun checkAllowed(m: Mod): Boolean {
		val allowed = isAllowed(m.getNameKey())
		m.setAllowed(allowed)
		return allowed
	}

	/** @return false if the current server blacklists the feature with this key. */
	fun isAllowed(key: String): Boolean {
		if (!shouldCheck || !isJoinServer()) return true

		val host: String = ServerUtils.normalizeHost(currentServerIP)
		return blm.getBlacklist().none { server ->
			ServerUtils.matchesDomain(host, server.getServerIp()) && server.getMods().contains(key)
		}
	}

	fun joinServer(ip: String?) {
		this.currentServerIP = ServerUtils.normalizeHost(ip)
		blm.check()
	}

	fun joinWorld() {
		this.currentServerIP = ServerUtils.normalizeHost(getServerIP())
		for (m in getInstance().getModManager().getMods()) {
			if (!checkAllowed(m) && m.isToggled()) {
				m.setToggled(false)
				getInstance().getNotificationManager().post(m.getName(), "Disabled due to serverside blacklist", NotificationType.INFO)
			}
		}
	}
}
