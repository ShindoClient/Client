package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class SkywarsQuickPlay : QuickPlay("Skywars", ResourceLocation("shindo/icons/hypixel/Skywars.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l s"))
        commands.add(QuickPlayCommand("Solo Normal", "/play solo_normal"))
        commands.add(QuickPlayCommand("Solo Insane", "/play solo_insane"))
        commands.add(QuickPlayCommand("Teams Normal", "/play teams_normal"))
        commands.add(QuickPlayCommand("Teams Insane", "/play teams_insane"))
        commands.add(QuickPlayCommand("Mega", "/play mega_normal"))

        this.setCommands(commands)
    }
}
