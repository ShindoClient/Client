package com.shindoclient.management.addon.context

import com.shindoclient.Shindo
import com.shindoclient.addon.api.ShindoGame
import com.shindoclient.management.notification.NotificationType
import net.minecraft.client.Minecraft
import net.minecraft.util.ChatComponentText

/** Keeps every Minecraft reference on the client side of the API. */
class ClientShindoGame : ShindoGame {
	private val mc: Minecraft = Minecraft.getMinecraft()

	// addScheduledTask runs inline on the main thread and queues when called from the network thread
	override fun printChat(message: String) {
		mc.addScheduledTask(Runnable { mc.thePlayer?.addChatMessage(ChatComponentText(message)) })
	}

	override fun sendChat(message: String) {
		mc.addScheduledTask(Runnable { mc.thePlayer?.sendChatMessage(message) })
	}

	override fun notify(title: String, message: String) {
		Shindo.getInstance().getNotificationManager().post(title, message, NotificationType.INFO)
	}

	override fun isInWorld() = mc.thePlayer != null && mc.theWorld != null
	override fun playerName(): String = mc.session.username
	override fun playerX() = mc.thePlayer?.posX ?: 0.0
	override fun playerY() = mc.thePlayer?.posY ?: 0.0
	override fun playerZ() = mc.thePlayer?.posZ ?: 0.0
	override fun serverAddress(): String? = if (mc.isSingleplayer) null else mc.currentServerData?.serverIP
	override fun fps() = Minecraft.getDebugFPS()
}
