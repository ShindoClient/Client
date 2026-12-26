package com.shindoclient.gui.minecraft.views

import com.shindoclient.events.impl.EventJoinServer
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiDisconnected
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.multiplayer.ServerAddress
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.network.NetHandlerLoginClient
import net.minecraft.client.resources.I18n
import net.minecraft.network.EnumConnectionState
import net.minecraft.network.NetworkManager
import net.minecraft.network.handshake.client.C00Handshake
import net.minecraft.network.login.client.C00PacketLoginStart
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatComponentTranslation
import java.awt.Color
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicInteger

class ConnectingScreen(parent: GuiScreen, server: ServerData) : McScreen(parent) {

	@Volatile
	private var networkManager: NetworkManager? = null

	@Volatile
	private var cancelled = false

	override val title: String
		get() = ""

	init {
		val client = Minecraft.getMinecraft()
		client.loadWorld(null)
		client.setServerData(server)
		connect(client, parent, server)
	}

	private fun connect(client: Minecraft, previous: GuiScreen, server: ServerData) {
		EventJoinServer(server.serverIP).call()

		Thread({
			var address: InetAddress? = null
			var port = 0

			try {
				if (cancelled) return@Thread

				val target = ServerAddress.fromString(server.serverIP)
				port = target.port
				address = InetAddress.getByName(target.ip)

				val manager = NetworkManager.createNetworkManagerAndConnect(address, port, client.gameSettings.isUsingNativeTransport)
				networkManager = manager
				manager.setNetHandler(NetHandlerLoginClient(manager, client, previous))
				manager.sendPacket(C00Handshake(47, target.ip, port, EnumConnectionState.LOGIN))
				manager.sendPacket(C00PacketLoginStart(client.session.profile))
			} catch (exception: UnknownHostException) {
				if (!cancelled) fail(client, previous, "Unknown host", exception)
			} catch (exception: Exception) {
				if (!cancelled) {
					val description = exception.toString().replace("$address:$port", "")
					fail(client, previous, description, exception)
				}
			}
		}, "Server Connector #" + CONNECTION_ID.incrementAndGet()).start()
	}

	private fun fail(client: Minecraft, previous: GuiScreen, description: String, exception: Exception) {
		ShindoLogger.error("Couldn't connect to server", exception)
		client.addScheduledTask(Runnable {
			client.displayGuiScreen(GuiDisconnected(previous, "connect.failed", ChatComponentTranslation("disconnect.genericReason", description)))
		})
	}

	override fun onInit() {
		button(I18n.format("gui.cancel"), width / 2 - 100, height / 4 + 132, 200) { close() }
	}

	override fun close() {
		cancelled = true
		networkManager?.closeChannel(ChatComponentText("Aborted"))
		super.close()
	}

	override fun updateScreen() {
		val manager = networkManager ?: return
		if (manager.isChannelOpen) manager.processReceivedPackets() else manager.checkDisconnected()
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		val status = if (networkManager == null) "connect.connecting" else "connect.authorizing"
		nvg.drawCenteredText(I18n.format(status), width / 2f, height / 2f - 46f, Color.WHITE, 11f, Fonts.MEDIUM)
	}

	private companion object {
		val CONNECTION_ID = AtomicInteger(0)
	}
}
