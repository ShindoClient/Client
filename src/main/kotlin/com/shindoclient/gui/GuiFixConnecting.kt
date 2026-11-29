package com.shindoclient.gui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiScreen
import net.minecraft.network.NetworkManager
import com.shindoclient.events.impl.EventJoinServer
import net.minecraft.client.multiplayer.ServerAddress
import net.minecraft.client.network.NetHandlerLoginClient
import net.minecraft.network.handshake.client.C00Handshake
import net.minecraft.network.EnumConnectionState
import net.minecraft.network.login.client.C00PacketLoginStart
import net.minecraft.client.gui.GuiDisconnected
import net.minecraft.util.ChatComponentTranslation
import net.minecraft.client.gui.GuiButton
import net.minecraft.util.ChatComponentText
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.resources.I18n
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.io.IOException
import java.lang.Exception
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.atomic.AtomicInteger

class GuiFixConnecting : GuiScreen {
    private var networkManager: NetworkManager? = null
    private var cancel = false
    private val previousGuiScreen: GuiScreen?

    constructor(p_i1181_1_: GuiScreen?, mcIn: Minecraft, p_i1181_3_: ServerData) {
        this.mc = mcIn
        this.previousGuiScreen = p_i1181_1_
        mcIn.loadWorld(null)
        mcIn.setServerData(p_i1181_3_)
        this.connectServerData(p_i1181_3_)
    }

    constructor(p_i1182_1_: GuiScreen?, mcIn: Minecraft, hostName: String?, port: Int) {
        this.mc = mcIn
        this.previousGuiScreen = p_i1182_1_
        mcIn.loadWorld(null)
        this.connect(hostName, port)
    }

    private fun connectServerData(serverData: ServerData) {
        EventJoinServer(serverData.serverIP).call()

        (object : Thread("Server Connector #" + CONNECTION_ID.incrementAndGet()) {
            override fun run() {
                var inetaddress: InetAddress? = null
                val serveraddress = ServerAddress.fromString(serverData.serverIP)
                val ip = serveraddress!!.getIP()
                val port = serveraddress.getPort()

                try {
                    if (cancel) {
                        return
                    }

                    inetaddress = InetAddress.getByName(ip)
                    networkManager = NetworkManager.createNetworkManagerAndConnect(inetaddress, port, mc.gameSettings.isUsingNativeTransport())
                    networkManager!!.setNetHandler(NetHandlerLoginClient(networkManager, mc, previousGuiScreen))
                    networkManager!!.sendPacket(C00Handshake(47, ip, port, EnumConnectionState.LOGIN))
                    networkManager!!.sendPacket(C00PacketLoginStart(mc.getSession().getProfile()))
                } catch (unknownhostexception: UnknownHostException) {
                    if (cancel) {
                        return
                    }

                    logger.error("Couldn\'t connect to server", unknownhostexception as Throwable)
                    mc.displayGuiScreen(GuiDisconnected(previousGuiScreen, "connect.failed", ChatComponentTranslation("disconnect.genericReason", *arrayOf<Any>("Unknown host"))))
                } catch (exception: Exception) {
                    if (cancel) {
                        return
                    }

                    logger.error("Couldn\'t connect to server", exception as Throwable)
                    var s = exception.toString()

                    if (inetaddress != null) {
                        val s1 = inetaddress.toString() + ":" + port
                        s = s.replace(s1.toRegex(), "")
                    }

                    mc.displayGuiScreen(GuiDisconnected(previousGuiScreen, "connect.failed", ChatComponentTranslation("disconnect.genericReason", *arrayOf<Any?>(s))))
                }
            }
        }).start()
    }

    private fun connect(ip: String?, port: Int) {
        EventJoinServer(ip).call()

        logger.info("Connecting to " + ip + ", " + port)
        (object : Thread("Server Connector #" + CONNECTION_ID.incrementAndGet()) {
            override fun run() {
                var inetaddress: InetAddress? = null

                try {
                    if (cancel) {
                        return
                    }

                    inetaddress = InetAddress.getByName(ip)
                    networkManager = NetworkManager.createNetworkManagerAndConnect(inetaddress, port, mc.gameSettings.isUsingNativeTransport())
                    networkManager!!.setNetHandler(NetHandlerLoginClient(networkManager, mc, previousGuiScreen))
                    networkManager!!.sendPacket(C00Handshake(47, ip, port, EnumConnectionState.LOGIN))
                    networkManager!!.sendPacket(C00PacketLoginStart(mc.getSession().getProfile()))
                } catch (unknownhostexception: UnknownHostException) {
                    if (cancel) {
                        return
                    }

                    logger.error("Couldn\'t connect to server", unknownhostexception as Throwable)
                    mc.displayGuiScreen(GuiDisconnected(previousGuiScreen, "connect.failed", ChatComponentTranslation("disconnect.genericReason", *arrayOf<Any>("Unknown host"))))
                } catch (exception: Exception) {
                    if (cancel) {
                        return
                    }

                    logger.error("Couldn\'t connect to server", exception as Throwable)
                    var s = exception.toString()

                    if (inetaddress != null) {
                        val s1 = inetaddress.toString() + ":" + port
                        s = s.replace(s1.toRegex(), "")
                    }

                    mc.displayGuiScreen(GuiDisconnected(previousGuiScreen, "connect.failed", ChatComponentTranslation("disconnect.genericReason", *arrayOf<Any?>(s))))
                }
            }
        }).start()
    }

    override fun updateScreen() {
        if (this.networkManager != null) {
            if (this.networkManager!!.isChannelOpen()) {
                this.networkManager!!.processReceivedPackets()
            } else {
                this.networkManager!!.checkDisconnected()
            }
        }
    }

    @Throws(IOException::class) override fun keyTyped(typedChar: Char, keyCode: Int) {}

    override fun initGui() {
        this.buttonList.clear()
        this.buttonList.add(GuiButton(0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.cancel")))
    }

    @Throws(IOException::class) override fun actionPerformed(button: GuiButton) {
        if (button.id == 0) {
            this.cancel = true

            if (this.networkManager != null) {
                this.networkManager!!.closeChannel(ChatComponentText("Aborted"))
            }

            this.mc.displayGuiScreen(this.previousGuiScreen)
        }
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        this.drawDefaultBackground()

        if (this.networkManager == null) {
            this.drawCenteredString(this.fontRendererObj, I18n.format("connect.connecting"), this.width / 2, this.height / 2 - 50, 16777215)
        } else {
            this.drawCenteredString(this.fontRendererObj, I18n.format("connect.authorizing"), this.width / 2, this.height / 2 - 50, 16777215)
        }

        super.drawScreen(mouseX, mouseY, partialTicks)
    }

    companion object {
        private val CONNECTION_ID = AtomicInteger(0)
        private val logger: Logger = LogManager.getLogger()
    }
}