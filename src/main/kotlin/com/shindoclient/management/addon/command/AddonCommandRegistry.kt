package com.shindoclient.management.addon.command

import com.shindoclient.logger.ShindoLogger

/** Chat commands registered by addons, typed as ".name arg1 arg2". */
class AddonCommandRegistry {
	private val commands = HashMap<String, (Array<String>) -> Unit>()

	fun register(newCommands: Map<String, (Array<String>) -> Unit>) {
		newCommands.forEach { (name, handler) ->
			if (commands.putIfAbsent(name, handler) != null) {
				ShindoLogger.warn("[ADDON] Command .$name is already registered, ignoring duplicate")
			}
		}
	}

	/** @return true if the message was an addon command and must not reach the server. */
	fun run(message: String): Boolean {
		if (!message.startsWith(".")) return false
		val parts = message.substring(1).trim().split(Regex("\\s+"))
		val handler = commands[parts[0].lowercase()] ?: return false
		try {
			handler(parts.drop(1).toTypedArray())
		} catch (t: Throwable) {
			ShindoLogger.error("[ADDON] Command .${parts[0]} failed: $t")
		}
		return true
	}
}
