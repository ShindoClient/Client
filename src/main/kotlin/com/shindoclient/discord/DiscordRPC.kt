package com.shindoclient.discord

import com.shindoclient.ShindoMeta
import com.jagrosh.discordipc.IPCClient
import com.jagrosh.discordipc.IPCListener
import com.jagrosh.discordipc.entities.RichPresence
import com.jagrosh.discordipc.exceptions.NoDiscordClientException
import java.time.OffsetDateTime

class DiscordRPC {
    var client: IPCClient? = null
        private set

    fun start() {
        client = IPCClient(1465100974950449323L)
        client!!.setListener(object : IPCListener {
            override fun onReady(client: IPCClient) {
                val builder = RichPresence.Builder()

                builder.setState(String.format("Playing %s v %s", ShindoMeta.CLIENT_NAME, ShindoMeta.VERSION_NUMBER))
                    .setStartTimestamp(OffsetDateTime.now())
                    .setLargeImage("icon")

                client.sendRichPresence(builder.build())
            }
        })

        try {
            client!!.connect()
        } catch (e: NoDiscordClientException) {
            e.printStackTrace()
        }
    }

    fun stop() {
        client!!.close()
    }

    val isStarted: Boolean
        get() = client != null
}
