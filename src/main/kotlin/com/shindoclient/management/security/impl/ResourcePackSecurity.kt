package com.shindoclient.management.security.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S48PacketResourcePackSend
import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.*

class ResourcePackSecurity: SecurityFeature() {
	@EventTarget
	fun EventReceivePacket.onReceivePacket() {
		if (this.packet is S48PacketResourcePackSend) {
			val pack = (this.packet as S48PacketResourcePackSend)

			val url = pack.url
			val hash = pack.hash

			if (url.lowercase(Locale.getDefault()).startsWith("level://")) {
				if (check(url, hash)) {
					this.isCancelled = true
				}
			}
		}
	}

	private fun check(url: String, hash: String?): Boolean {
		var url = url
		try {
			val uri = URI(url)

			val scheme = uri.scheme
			val isLevelProtocol = "level" == scheme

			if (!("http" == scheme || "https" == scheme || isLevelProtocol)) {
				throw URISyntaxException(url, "Wrong protocol")
			}

			url = URLDecoder.decode(url.substring("level://".length), StandardCharsets.UTF_8.toString())

			if (isLevelProtocol && (url.contains("..") || !url.endsWith("/resources.zip"))) {
				throw URISyntaxException(url, "Invalid levelstorage resource pack path")
			}

			return false
		} catch (e: Exception) {
			ShindoLogger.error("ResourcePackSecurity: Invalid resource pack URL: $url, hash: $hash", e)
			return true
		}
	}
}
