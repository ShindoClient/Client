package com.shindoclient.discord

import com.jagrosh.discordipc.IPCClient
import com.jagrosh.discordipc.IPCListener
import com.jagrosh.discordipc.entities.RichPresence
import com.jagrosh.discordipc.exceptions.NoDiscordClientException
import com.shindoclient.ShindoMeta
import java.time.OffsetDateTime

class DiscordRPC {
	private var client: IPCClient? = null

	fun start() {
		client = IPCClient(0) // TODO: ADD SHINDO CLIENT ID
		client?.setListener(object: IPCListener {
			override fun onReady(client: IPCClient) {
				val builder = RichPresence.Builder()

				builder.setState(String.format("Playing %s v %s", ShindoMeta.CLIENT_NAME, ShindoMeta.VERSION_NUMBER)).setStartTimestamp(OffsetDateTime.now()).setLargeImage("icon")

				client.sendRichPresence(builder.build())
			}
		})

		try {
			client?.connect()
		} catch (e: NoDiscordClientException) {
			e.printStackTrace()
		}
	}

	fun stop() {
		client?.close()
	}

	fun getClient(): IPCClient? {
		return client
	}

	fun isStarted(): Boolean {
		return client != null
	}
}
