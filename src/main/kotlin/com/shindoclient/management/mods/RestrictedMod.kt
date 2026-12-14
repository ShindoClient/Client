package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.management.notification.NotificationType
import com.shindoclient.management.remote.blacklists.BlacklistManager
import com.shindoclient.management.remote.blacklists.Server
import com.shindoclient.utils.ServerUtils
import com.shindoclient.utils.ServerUtils.getServerIP
import com.shindoclient.utils.ServerUtils.isJoinServer

class RestrictedMod {
	var currentServerIP: String? = ""
	var shouldCheck: Boolean = true

	var blm: BlacklistManager = getInstance().getBlacklistManager()

	fun checkAllowed(m: Mod): Boolean {
		if (shouldCheck && isJoinServer()) {
			val host: String? = ServerUtils.normalizeHost(currentServerIP)
			val servers: MutableList<Server> = blm.getBlacklist()
			for (server in servers) {
				if (ServerUtils.matchesDomain(host, server.getServerIp())) {
					val blacklistedMods: MutableList<String?> = server.getMods()
					if (blacklistedMods.contains(m.getNameKey())) {
						m.setAllowed(false)
						return false
					}
				}
			}
		}
		m.setAllowed(true)
		return true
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
