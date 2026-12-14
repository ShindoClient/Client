package com.shindoclient.utils

import net.minecraft.client.Minecraft
import net.minecraft.entity.Entity


object ServerUtils {
	private val mc: Minecraft = Minecraft.getMinecraft()

	@JvmStatic
	fun isInTablist(entity: Entity): Boolean {
		if (isJoinServer() && mc.netHandler != null) {
			for (playerInfo in mc.netHandler.playerInfoMap) {
				if (playerInfo?.gameProfile != null && playerInfo.gameProfile.name.contains(entity.name)) {
					return true
				}
			}
		}
		return false
	}

	@JvmStatic
	fun isJoinServer(): Boolean {
		return !mc.isSingleplayer && mc.currentServerData != null
	}

	@JvmStatic
	fun getServerIP(): String? {
		if (isJoinServer()) {
			return mc.currentServerData.serverIP
		}
		return "Single Player"
	}

	@JvmStatic
	fun normalizeHost(rawIp: String?): String {
		if (rawIp == null) {
			return ""
		}
		var host = rawIp.trim { it <= ' ' }.lowercase()
		val colon = host.indexOf(':')
		if (colon >= 0) {
			host = host.substring(0, colon)
		}
		while (host.endsWith(".")) {
			host = host.substring(0, host.length - 1)
		}
		return host
	}

	@JvmStatic
	fun matchesDomain(host: String?, domain: String?): Boolean {
		val normalizedHost = normalizeHost(host)
		val normalizedDomain = normalizeHost(domain)
		if (normalizedHost.isEmpty() || normalizedDomain.isEmpty() || "null" == normalizedDomain) {
			return false
		}
		return normalizedHost == normalizedDomain || normalizedHost.endsWith(".$normalizedDomain")
	}

	@JvmStatic
	fun getPing(): Int {
		if (mc.isSingleplayer || !isJoinServer()) {
			return 0
		}
		return mc.currentServerData.pingToServer.toInt()
	}

	@JvmStatic
	fun isHypixel(): Boolean {
		return isJoinServer() && matchesDomain(getServerIP(), "hypixel.net")
	}

	@JvmStatic
	fun isMinemen(): Boolean {
		return isJoinServer() && matchesDomain(getServerIP(), "minemen.club")
	}
}
