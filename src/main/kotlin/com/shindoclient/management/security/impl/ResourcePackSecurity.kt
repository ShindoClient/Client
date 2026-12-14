package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S48PacketResourcePackSend
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.*

class ResourcePackSecurity: SecurityFeature() {
	@EventTarget
	fun onReceivePacket(event: EventReceivePacket) {
		if (event.packet is S48PacketResourcePackSend) {
			val pack = event.packet as S48PacketResourcePackSend

			val url = pack.url
			val hash = pack.hash

			if (isInvalid(url, hash)) {
				event.isCancelled = true
			}
		}
	}

	private fun isInvalid(url: String?, hash: String?): Boolean {
		if (url == null || url.trim { it <= ' ' }.isEmpty()) {
			return true
		}

		if (!hash.isNullOrEmpty() && !hash.matches("[0-9a-fA-F]{1,64}".toRegex())) {
			return true
		}

		try {
			val uri = URI(url)
			val scheme = uri.scheme ?: return true

			val lowerScheme = scheme.lowercase(Locale.getDefault())
			val isLevelProtocol = "level" == lowerScheme
			val isHttp = "http" == lowerScheme || "https" == lowerScheme

			if (!isHttp && !isLevelProtocol) {
				return true
			}

			if (isHttp) {
				val host = uri.host
				return host == null || host.isEmpty()
			}

			val rawPath = url.substring("level://".length)
			val decoded = URLDecoder.decode(rawPath, StandardCharsets.UTF_8.name())
			if (decoded.contains("..") || decoded.contains("\\") || decoded.startsWith("/") || !decoded.endsWith("/resources.zip")) {
				return true
			}

			return false
		} catch (e: Exception) {
			return true
		}
	}
}
