package com.shindoclient.management.mods.impl

import com.shindoclient.discord.DiscordRPC
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.Shinconic
import com.shindoclient.management.nanovg.font.lucide.Lucide

class DiscordRPCMod: Mod(Shinconic.MOD_DISCORD_RPC, TranslateText.DISCORD_RPC, TranslateText.DISCORD_RPC_DESCRIPTION, ModCategory.OTHER, "", false) {
	private val discord = DiscordRPC()

	override fun onEnable() {
		super.onEnable()
		discord.start()
	}

	override fun onDisable() {
		super.onDisable()
		if (discord.isStarted()) {
			discord.stop()
		}
	}
}
