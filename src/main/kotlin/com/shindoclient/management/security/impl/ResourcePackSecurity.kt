package com.shindoclient.management.security.impl

import com.shindoclient.events.impl.EventReceivePacket
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S48PacketResourcePackSend
import com.shindoclient.events.EventTarget
import java.lang.Exception
import java.net.URI
import java.net.URISyntaxException
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale

class ResourcePackSecurity : SecurityFeature() {
    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S48PacketResourcePackSend) {
            val pack = (event.getPacket() as S48PacketResourcePackSend)

            val url = pack.getURL()
            val hash = pack.getHash()

            if (url.lowercase(Locale.getDefault()).startsWith("level://")) {
                if (check(url, hash)) {
                    event.setCancelled(true)
                }
            }
        }
    }

    private fun check(url: String, hash: String?): Boolean {
        var url = url
        try {
            val uri = URI(url)

            val scheme = uri.getScheme()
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
            return true
        }
    }
}
