package com.shindoclient.logger

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object ShindoLogger {
	private val logger: Logger = LogManager.getLogger("Shindo Client")

	@JvmStatic
	fun info(message: String?) {
		logger.info("[SC/INFO] $message")
	}

	@JvmStatic
	fun warn(message: String?) {
		logger.warn("[SC/WARN] $message")
	}

	@JvmStatic
	fun warn(message: String?, t: Throwable?) {
		logger.warn("[SC/WARN] $message", t)
	}

	fun error(message: String?) {
		logger.error("[SC/ERROR] $message")
	}

	@JvmStatic
	fun error(message: String?, e: Exception?) {
		logger.error("[SC/ERROR] $message", e)
	}

	@JvmStatic
	fun error(message: String?, t: Throwable?) {
		logger.error("[SC/ERROR] $message", t)
	}

	fun getLogger(): Logger {
		return logger
	}
}
