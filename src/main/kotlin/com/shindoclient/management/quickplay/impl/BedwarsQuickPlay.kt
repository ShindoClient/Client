package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class BedwarsQuickPlay : QuickPlay("Bedwars", ResourceLocation("shindo/icons/hypixel/Bedwars.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l b"))
        commands.add(QuickPlayCommand("Solo", "/play bedwars_eight_one"))
        commands.add(QuickPlayCommand("Double", "/play bedwars_eight_two"))
        commands.add(QuickPlayCommand("3v3v3v3", "/play bedwars_four_three"))
        commands.add(QuickPlayCommand("4v4v4v4", "/play bedwars_four_four"))
        commands.add(QuickPlayCommand("4v4", "/play bedwars_two_four"))
        commands.add(QuickPlayCommand("Castle", "/play bedwars_castle"))

        this.setCommands(commands)
    }
}
