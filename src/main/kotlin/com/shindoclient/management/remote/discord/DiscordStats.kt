package com.shindoclient.management.remote.discord

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.ShindoMeta
import com.shindoclient.utils.JsonUtils.getIntProperty
import com.shindoclient.utils.Multithreading.runAsync
import com.shindoclient.utils.network.HttpUtils.readJson
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.Volatile


/**
 * I know what people are like so il explain this class .
 * This class checks the discord api to see how many members the shindo server has
 * you can see this within the ui from the home screen in the mod menu
 */
class DiscordStats {
	private val CACHE_TTL_MS = 10L * 60L * 1000L // 10 minutes

	@Volatile private var membersCount = -1

	@Volatile private var membersOnline = -1

	@Volatile private var lastFetchMs = 0L
	private val fetching = AtomicBoolean(false)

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
		val now = System.currentTimeMillis()
		if (lastFetchMs > 0L && (now - lastFetchMs) < CACHE_TTL_MS) {
			return
		}
		if (!fetching.compareAndSet(false, true)) {
			return
		}
		runAsync(Runnable {
			try {
				checkDiscordValues()
			} finally {
				fetching.set(false)
			}
		})
	}

	fun checkDiscordValues() {
		val discordStats = getInstance().getDiscordStats()
		val jsonObject = readJson(ShindoMeta.DISCORD_SERVER_MEMBER_COUNT_API, null)

		if (jsonObject != null) {
			discordStats.setMemberCount(getIntProperty(jsonObject, "approximate_member_count", -1))
			discordStats.setMemberOnline(getIntProperty(jsonObject, "approximate_presence_count", -1))
			lastFetchMs = System.currentTimeMillis()
		}
	}
}
