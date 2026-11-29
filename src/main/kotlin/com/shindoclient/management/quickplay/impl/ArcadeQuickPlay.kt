package com.shindoclient.management.quickplay.impl

import com.shindoclient.management.quickplay.QuickPlay
import com.shindoclient.management.quickplay.QuickPlayCommand
import net.minecraft.util.ResourceLocation
import java.util.ArrayList

class ArcadeQuickPlay : QuickPlay("Arcade", ResourceLocation("shindo/icons/hypixel/Arcade.png")) {
    override fun addCommands() {
        val commands = ArrayList<QuickPlayCommand?>()

        commands.add(QuickPlayCommand("Lobby", "/l a"))
        commands.add(QuickPlayCommand("Hole In The Wall", "/play arcade_hole_in_the_wall"))
        commands.add(QuickPlayCommand("Football", "/play arcade_soccer"))
        commands.add(QuickPlayCommand("Bounty Hunters", "/play arcade_bounty_hunters"))
        commands.add(QuickPlayCommand("Pixel Painters", "/play arcade_pixel_painters"))
        commands.add(QuickPlayCommand("Dragon Walls", "/play arcade_dragon_wars"))
        commands.add(QuickPlayCommand("Ender Spleef", "/play arcade_ender_spleef"))

        commands.add(QuickPlayCommand("Galaxy Wars", "/play arcade_starwars"))
        commands.add(QuickPlayCommand("Throw Out", "/play arcade_throw_out"))
        commands.add(QuickPlayCommand("Capture The Wool", "/play arcade_pvp_ctw"))
        commands.add(QuickPlayCommand("Party Games", "/play arcade_party_games_1"))
        commands.add(QuickPlayCommand("Farm Hunt", "/play arcade_farm_hunt"))
        commands.add(QuickPlayCommand("Zombies Dead End", "/play arcade_zombies_dead_end"))
        commands.add(QuickPlayCommand("Zombies Bad Blood", "/play arcade_zombies_bad_blood"))

        commands.add(QuickPlayCommand("Zombies Alien Arcadium", "/play arcade_zombies_alien_arcadium"))
        commands.add(QuickPlayCommand("Hide & Seek Prop Hunt", "/play arcade_hide_and_seek_prop_hunt"))
        commands.add(QuickPlayCommand("Hide & Seek Party Pooper", "/play arcade_hide_and_seek_party_pooper"))
        commands.add(QuickPlayCommand("Hypixel Says", "/play arcade_simon_says"))
        commands.add(QuickPlayCommand("Mini Walls", "/play arcade_mini_walls"))
        commands.add(QuickPlayCommand("Blocking Dead", "/play arcade_day_one"))

        this.setCommands(commands)
    }
}
