package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class MurderMysteryQuickPlay : QuickPlay("Murder", ResourceLocation("shindo/icons/hypixel/MurderMystery.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l mm"))
        commands.add(QuickPlayCommand("Classic", "/play murder_classic"))
        commands.add(QuickPlayCommand("Double Up", "/play murder_double_up"))
        commands.add(QuickPlayCommand("Assasins", "/play murder_assassins"))
        commands.add(QuickPlayCommand("Infection", "/play murder_infection"))

        this.setCommands(commands)
    }
}