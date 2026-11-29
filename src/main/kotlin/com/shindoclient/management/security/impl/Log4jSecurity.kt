package com.shindoclient.management.security.impl

import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.events.impl.EventReceivePacket
import net.minecraft.network.play.server.S02PacketChat
import com.shindoclient.management.security.SecurityFeature
import net.minecraft.network.play.server.S29PacketSoundEffect
import com.shindoclient.events.EventTarget
import java.util.regex.Pattern

class Log4jSecurity : SecurityFeature() {
    private val pattern: Pattern = Pattern.compile(".*\\$\\{[^}]*\\}.*")

    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (event.getPacket() is S29PacketSoundEffect) {
            val sound = event.getPacket() as S29PacketSoundEffect
            val name = sound.getSoundName()

            if (pattern.matcher(name).matches()) {
                event.setCancelled(true)
            }
        }

        if (event.getPacket() is S02PacketChat) {
            val chat = (event.getPacket() as S02PacketChat)
            val component = chat.getChatComponent()

            if (pattern.matcher(component.getUnformattedText()).matches() || pattern.matcher(component.getFormattedText()).matches()) {
                event.setCancelled(true)
            }
        }
    }

    @EventTarget fun onChat(event: EventSendChat) {
        if (pattern.matcher(event.getMessage()).matches()) {
            event.setCancelled(true)
        }
    }
}
