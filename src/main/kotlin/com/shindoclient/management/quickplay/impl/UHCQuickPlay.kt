package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class UHCQuickPlay : QuickPlay("UHC", ResourceLocation("shindo/icons/hypixel/UHC.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l hc"))
        commands.add(QuickPlayCommand("Solo", "/play uhc_solo"))
        commands.add(QuickPlayCommand("Teams", "/play uhc_teams"))
        commands.add(QuickPlayCommand("Events Mode", "/play /play uhc_events"))

        this.setCommands(commands)
    }
}