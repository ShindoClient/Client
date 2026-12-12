package com.shindoclient.management.remote.discord

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson


/**
 * I know what people are like so il explain this class .
 * This class checks the discord api to see how many members the shindo server has
 * you can see this within the ui from the home screen in the mod menu
 */
class DiscordStats {
	var membersCount: Int = -1
	var membersOnline: Int = -1

	fun setMemberCount(`in`: Int) {
		this.membersCount = `in`
	}

	fun getMemberCount(): Int {
		return membersCount
	}

	fun setMemberOnline(`in`: Int) {
		this.membersOnline = `in`
	}

	fun getMemberOnline(): Int {
		return membersOnline
	}

	fun check() {
		runAsync(Runnable { this.checkDiscordValues() })
	}

	fun checkDiscordValues() {
		val discordStats = getInstance().getDiscordStats()
		val jsonObject = readJson(ShindoMeta.DISCORD_SERVER_MEMBER_COUNT_API, null)

		if (jsonObject != null) {
			discordStats.setMemberCount(JsonUtils.getIntProperty(jsonObject, "approximate_member_count", -1))
			discordStats.setMemberOnline(JsonUtils.getIntProperty(jsonObject, "approximate_presence_count", -1))
		}
	}
}
