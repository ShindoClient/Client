package com.shindoclient.management.remote.blacklists

import java.util.concurrent.CopyOnWriteArrayList

class Server {
	private val serverIp: String
	private val mods: CopyOnWriteArrayList<String>

	constructor(serverIp: String, mods: CopyOnWriteArrayList<String>) {
		this.serverIp = serverIp
		this.mods = mods
	}

	fun getServerIp(): String {
		return serverIp
	}

	fun getMods(): CopyOnWriteArrayList<String> {
		return mods
	}
}