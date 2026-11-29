package com.shindoclient.logger

import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.lang.Exception

object ShindoLogger {
    val logger: Logger = LogManager.getLogger("Glide Client")

    @JvmStatic fun info(message: String?) {
        logger.info("[GC/INFO] " + message)
    }

    @JvmStatic fun warn(message: String?) {
        logger.warn("[GC/WARN] " + message)
    }

    @JvmStatic fun warn(message: String?, t: Throwable?) {
        logger.warn("[GC/WARN] " + message, t)
    }

    fun error(message: String?) {
        logger.error("[GC/ERROR] " + message)
    }

    @JvmStatic fun error(message: String?, e: Exception?) {
        logger.error("[GC/ERROR] " + message, e)
    }

    @JvmStatic fun error(message: String?, t: Throwable?) {
        logger.error("[GC/ERROR] " + message, t)
    }

    fun getLogger(): Logger? {
        return logger
    }
}
