package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class TNTQuickPlay : QuickPlay("TNT", ResourceLocation("shindo/icons/hypixel/TNT.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l tnt"))
        commands.add(QuickPlayCommand("TNT Run", "/play tnt_tntrun"))
        commands.add(QuickPlayCommand("PVP Run", "/play tnt_pvprun"))
        commands.add(QuickPlayCommand("Bow Spleef", "/play tnt_bowspleef"))
        commands.add(QuickPlayCommand("TNT Tag", "/play tnt_tntag"))
        commands.add(QuickPlayCommand("TNT Wizards", "/play tnt_capture"))

        this.setCommands(commands)
    }
}