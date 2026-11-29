package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class DuelsQuickPlay : QuickPlay("Duels", ResourceLocation("shindo/icons/hypixel/Duels.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l 1v1"))
        commands.add(QuickPlayCommand("Classic", "/play duels_classic_duel"))
        commands.add(QuickPlayCommand("Solo SkyWars", "/play duels_sw_duel"))
        commands.add(QuickPlayCommand("Doubles SkyWars", "/play duels_sw_doubles"))
        commands.add(QuickPlayCommand("Solo Bow", "/play duels_bow_duel"))
        commands.add(QuickPlayCommand("Solo UHC", "/play duels_uhc_duel"))
        commands.add(QuickPlayCommand("Double UHC", "/play duels_uhc_doubles"))

        commands.add(QuickPlayCommand("Teams UHC", "/play duels_uhc_four"))
        commands.add(QuickPlayCommand("Deathmatch UHC", "/play duels_uhc_meetup"))
        commands.add(QuickPlayCommand("Solo NoDebuff", "/play duels_potion_duel"))
        commands.add(QuickPlayCommand("Solo Combo", "/play duels_combo_duel"))
        commands.add(QuickPlayCommand("Solo Potion", "/play duels_potion_duel"))
        commands.add(QuickPlayCommand("Solo OP", "/play duels_op_duel"))
        commands.add(QuickPlayCommand("Doubles OP", "/play duels_op_doubles"))

        commands.add(QuickPlayCommand("Solo Mega Walls", "/play duels_mw_duel"))
        commands.add(QuickPlayCommand("Doubles Mega Walls", "/play duels_mw_doubles"))
        commands.add(QuickPlayCommand("Sumo", "/play duels_sumo_duel"))
        commands.add(QuickPlayCommand("Solo Blitz", "/play duels_blitz_duel"))
        commands.add(QuickPlayCommand("Solo Bow Spleef", "/play duels_bowspleef_duel"))
        commands.add(QuickPlayCommand("Bridge 1v1", "/play duels_bridge_duel"))
        commands.add(QuickPlayCommand("Bridge 2v2", "/play duels_bridge_doubles\""))

        commands.add(QuickPlayCommand("Bridge 4v4", "/play duels_bridge_four"))
        commands.add(QuickPlayCommand("Bridge 2v2v2v2", "/play duels_bridge_2v2v2v2"))
        commands.add(QuickPlayCommand("Bridge 3v3v3v3", "/play duels_bridge_3v3v3v3"))

        this.setCommands(commands)
    }
}