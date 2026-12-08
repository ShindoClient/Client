package com.shindoclient.management.remote.discord

import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading

/**
 * I know what people are like so il explain this class .
 * This class checks the discord api to see how many members the shindo server has
 * you can see this within the ui from the home screen in the mod menu
 */
class DiscordStats {
	var memberCount: Int = -1
		set(in) {
			field = `in`
		}
	var memberOnline: Int = -1
		set(in) {
			field = `in`
		}

	fun check() {
		Multithreading.runAsync(Runnable { this.checkDiscordValues() })
	}

	fun checkDiscordValues() {
		val discordStats: DiscordStats = Shindo.getInstance().getDiscordStats()
		val jsonObject: JsonObject? = readJson(ShindoMeta.DISCORD_SERVER_MEMBER_COUNT_API, null)

		if (jsonObject != null) {
			discordStats.memberCount = JsonUtils.getIntProperty(jsonObject, "approximate_member_count", -1)
			discordStats.memberOnline = JsonUtils.getIntProperty(jsonObject, "approximate_presence_count", -1)
		}
	}
}
