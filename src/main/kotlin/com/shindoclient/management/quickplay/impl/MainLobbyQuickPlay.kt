package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class MainLobbyQuickPlay : QuickPlay("MainLobby", ResourceLocation("shindo/icons/hypixel/MainLobby.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/lobby main"))

        this.setCommands(commands)
    }
}