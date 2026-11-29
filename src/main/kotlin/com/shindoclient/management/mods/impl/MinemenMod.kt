package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.events.impl.EventReceivePacket
import net.minecraft.network.play.server.S02PacketChat
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class MinemenMod : Mod(Icons.QUESTION_CIRCLE_24, TranslateText.MINEMEN, TranslateText.MINEMEN_DESCRIPTION, ModCategory.OTHER, "", false) {
    private val autoPlaySetting = BooleanSetting(TranslateText.AUTO_PLAY, this, false)

    @EventTarget fun onReceivePacket(event: EventReceivePacket) {
        if (autoPlaySetting.isToggled() && event.getPacket() is S02PacketChat) {
            val chatPacket = event.getPacket() as S02PacketChat
            val raw = chatPacket.getChatComponent().toString()

            if (raw.contains("clickEvent=ClickEvent{action=RUN_COMMAND, value='/requeue")) {
                mc.thePlayer.sendChatMessage("/requeue")
            }
        }
    }
}
