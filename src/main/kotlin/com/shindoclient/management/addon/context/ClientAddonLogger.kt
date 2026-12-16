package com.shindoclient.management.addon.context

import com.shindoclient.addon.api.AddonLogger
import com.shindoclient.logger.ShindoLogger

/** Prefixes every line with the addon id. */
class ClientAddonLogger(private val addonId: String) : AddonLogger {
	override fun info(message: String) = ShindoLogger.info("[$addonId] $message")

	override fun warn(message: String) = ShindoLogger.warn("[$addonId] $message")

	override fun error(message: String, cause: Throwable?) {
		ShindoLogger.error("[$addonId] $message")
		cause?.printStackTrace()
	}
}
