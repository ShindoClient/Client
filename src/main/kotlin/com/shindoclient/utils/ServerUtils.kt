package com.shindoclient.utils

import net.minecraft.client.Minecraft
import net.minecraft.entity.Entity


object ServerUtils {
    private val mc: Minecraft = Minecraft.getMinecraft()

    @JvmStatic
    fun isInTablist(entity: Entity): Boolean {
        if (isJoinServer()) {
            for (item in mc.netHandler.playerInfoMap) {
                val playerInfo = item

                if (playerInfo != null && playerInfo.gameProfile != null && playerInfo.gameProfile.name.contains(entity.name)) {
                    return true
                }
            }
        }
        return false
    }

    @JvmStatic
    fun isJoinServer(): Boolean {
        return !mc.isSingleplayer && mc.currentServerData != null
    }

    @JvmStatic
    fun getServerIP(): String {

        val ip: String = if (isJoinServer()) {
            mc.currentServerData.serverIP
        } else {
            "Single Player"
        }

        return ip
    }

    @JvmStatic
    fun getPing(): Int {
        return if (mc.isSingleplayer || !isJoinServer()) {
            0
        } else {
            mc.currentServerData.pingToServer.toInt()
        }
    }

    @JvmStatic
    fun isHypixel(): Boolean {
        return getServerIP().contains("hypixel")
    }

    @JvmStatic
    fun isMinemen(): Boolean {
        return getServerIP().contains("minemen")
    }
}
