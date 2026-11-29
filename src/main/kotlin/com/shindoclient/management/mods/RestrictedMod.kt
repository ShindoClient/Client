package com.shindoclient.management.mods

import com.shindoclient.Shindo
import com.shindoclient.utils.ServerUtils
import com.shindoclient.management.notification.NotificationType
import com.shindoclient.management.remote.blacklists.BlacklistManager
import com.shindoclient.management.remote.blacklists.Server

class RestrictedMod {
    var currentServerIP: String = ""
    var shouldCheck: Boolean = true

    var blm: BlacklistManager = Shindo.Companion.getInstance().getBlacklistManager()

    fun checkAllowed(m: Mod): Boolean {
        if (shouldCheck) {
            val servers: MutableList<Server> = blm.getBlacklist()
            for (server in servers) {
                if (currentServerIP.contains(server.getServerIp())) {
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
        blm.check()
    }

    fun joinWorld() {
        this.currentServerIP = ServerUtils.getServerIP()
        for (m in Shindo.Companion.getInstance().getModManager().getMods()) {
            if (!checkAllowed(m) && m.isToggled()) {
                m.setToggled(false)
                Shindo.Companion.getInstance().getNotificationManager().post(m.getName(), "Disabled due to serverside blacklist", NotificationType.INFO)
            }
        }
    }
}
