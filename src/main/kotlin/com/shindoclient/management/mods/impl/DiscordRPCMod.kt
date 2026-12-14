package com.shindoclient.management.mods.impl

import com.glideclient.integrations.discord.RichPresence
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.Shinconic

class DiscordRPCMod: Mod(Shinconic.MOD_DISCORD_RPC, TranslateText.DISCORD_RPC, TranslateText.DISCORD_RPC_DESCRIPTION, ModCategory.OTHER, "", false) {

	private val richPresence = RichPresence()

	public override fun onEnable() {
		super.onEnable()
		richPresence.start()
	}

	public override fun onDisable() {
		super.onDisable()
		richPresence.stop()
	}

	fun getRichPresence(): RichPresence {
		return richPresence
	}
}
