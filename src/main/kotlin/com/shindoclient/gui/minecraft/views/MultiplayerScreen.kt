package com.shindoclient.gui.minecraft.views

import com.shindoclient.Shindo
import com.shindoclient.gui.GuiFixConnecting
import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.gui.minecraft.comps.McList
import com.shindoclient.gui.minecraft.comps.McServerIcons
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiScreenAddServer
import net.minecraft.client.gui.GuiScreenServerList
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.multiplayer.ServerList
import net.minecraft.client.network.LanServerDetector
import net.minecraft.client.network.OldServerPinger
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.net.UnknownHostException
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.Executors

class MultiplayerScreen(parent: GuiScreen?) : McScreen(parent) {

	private sealed class Entry {
		class Saved(val server: ServerData, val index: Int) : Entry()
		object Scanning : Entry()
		class Lan(val server: LanServerDetector.LanServer) : Entry()
	}

	private var servers: ServerList? = null
	private var entries: List<Entry> = emptyList()

	private val pinger = OldServerPinger()
	private val pinged: MutableSet<ServerData> = Collections.newSetFromMap(IdentityHashMap())
	private val icons = McServerIcons()

	private val lanServers = LanServerDetector.LanServerList()
	private var lanDetector: LanServerDetector.ThreadLanServerFind? = null
	private var discovered: List<LanServerDetector.LanServer> = emptyList()

	private val list = McList({ entries }) { nvg, entry, x, y, width, mouseX, mouseY -> drawEntry(nvg, entry, x, y, width, mouseX, mouseY) }

	private var selectButton: McButton? = null
	private var savedButtons: List<McButton> = emptyList()

	override val title: String
		get() = I18n.format("multiplayer.title")

	override fun onInit() {
		Keyboard.enableRepeatEvents(true)

		if (servers == null) {
			servers = ServerList(mc).also { it.loadServerList() }
		}
		startLanDetector()
		rebuildEntries()

		list.setBounds(width, 32, height - 64, 305)

		val center = width / 2
		val edit = button(I18n.format("selectServer.edit"), center - 154, height - 28, 70) { edit() }
		val delete = button(I18n.format("selectServer.delete"), center - 74, height - 28, 70) { delete() }
		selectButton = button(I18n.format("selectServer.select"), center - 154, height - 52, 100) { connectSelected() }
		button(I18n.format("selectServer.direct"), center - 50, height - 52, 100) { directConnect() }
		button(I18n.format("selectServer.add"), center + 54, height - 52, 100) { addServer() }
		button(I18n.format("selectServer.refresh"), center + 4, height - 28, 70) { mc.displayGuiScreen(MultiplayerScreen(parent)) }
		button(I18n.format("gui.cancel"), center + 80, height - 28, 75) { close() }

		savedButtons = listOf(edit, delete)
		updateButtons()
	}

	private fun startLanDetector() {
		if (lanDetector != null) return

		try {
			lanDetector = LanServerDetector.ThreadLanServerFind(lanServers).also { it.start() }
		} catch (exception: Exception) {
			ShindoLogger.error("Unable to start LAN server detection", exception)
		}
	}

	private fun rebuildEntries() {
		val saved = servers ?: return

		entries = (0 until saved.countServers()).map { Entry.Saved(saved.getServerData(it), it) } +
			Entry.Scanning +
			discovered.map { Entry.Lan(it) }

		if (list.selectedIndex >= entries.size || entries.getOrNull(list.selectedIndex) == Entry.Scanning) {
			list.selectedIndex = -1
		}
	}

	private fun updateButtons() {
		val selected = list.selected
		selectButton?.enabled = selected != null && selected != Entry.Scanning
		savedButtons.forEach { it.enabled = selected is Entry.Saved }
	}

	override fun updateScreen() {
		super.updateScreen()

		if (lanServers.getWasUpdated()) {
			discovered = lanServers.getLanServers().toList()
			lanServers.setWasNotUpdated()
			rebuildEntries()
			updateButtons()
		}

		pinger.pingPendingNetworks()
	}

	override fun onGuiClosed() {
		Keyboard.enableRepeatEvents(false)

		lanDetector?.interrupt()
		lanDetector = null

		pinger.clearPendingNetworks()
		pinged.removeIf { it.pingToServer == -2L }
		icons.dispose(Shindo.getInstance().getNanoVGManager())
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		list.render(nvg, mouseX, mouseY)
	}

	private fun drawEntry(nvg: NanoVGManager, entry: Entry, x: Float, y: Float, width: Float, mouseX: Int, mouseY: Int) {
		when (entry) {
			is Entry.Saved -> drawServer(nvg, entry, x, y, width, mouseX, mouseY)

			Entry.Scanning -> {
				val dots = arrayOf("O o o", "o O o", "o o O", "o O o")[(System.currentTimeMillis() / 300 % 4).toInt()]
				nvg.drawCenteredText(I18n.format("lanServer.scanning"), x + width / 2f, y + 12f, Color.WHITE, 9f, Fonts.MEDIUM)
				nvg.drawCenteredText(dots, x + width / 2f, y + 23f, Color(150, 150, 150), 8f, Fonts.REGULAR)
			}

			is Entry.Lan -> {
				val address = if (mc.gameSettings.hideServerAddress) I18n.format("selectServer.hiddenAddress") else entry.server.serverIpPort
				nvg.drawText(I18n.format("lanServer.title"), x + 36f, y + 3f, Color.WHITE, 10f, Fonts.SEMIBOLD)
				McText.draw(nvg, entry.server.serverMotd, x + 36f, y + 14f, width - 40f, Color(170, 170, 170), 8f)
				McText.draw(nvg, address, x + 36f, y + 23f, width - 40f, Color(110, 110, 110), 8f)
			}
		}
	}

	private fun ping(server: ServerData) {
		if (!pinged.add(server)) return

		server.pingToServer = -2L
		server.serverMOTD = ""
		server.populationInfo = ""

		PING_EXECUTOR.submit {
			try {
				pinger.ping(server)
			} catch (exception: UnknownHostException) {
				server.pingToServer = -1L
				server.serverMOTD = "\u00A74" + I18n.format("multiplayer.status.cannot_resolve")
			} catch (exception: Exception) {
				server.pingToServer = -1L
				server.serverMOTD = "\u00A74" + I18n.format("multiplayer.status.cannot_connect")
			}
		}
	}

	private fun drawServer(nvg: NanoVGManager, entry: Entry.Saved, x: Float, y: Float, width: Float, mouseX: Int, mouseY: Int) {
		val server = entry.server
		ping(server)

		val textX = x + 36f
		val outdated = server.version != PROTOCOL
		val status = if (outdated) "\u00A74${server.gameVersion}" else server.populationInfo ?: ""
		val statusWidth = nvg.getTextWidth(status.replace(FORMATTING, ""), 8f, Fonts.REGULAR)
		val statusX = x + width - 18f - statusWidth

		nvg.drawText(nvg.getLimitText(server.serverName, 10f, Fonts.SEMIBOLD, statusX - textX - 12f), textX, y + 3f, Color.WHITE, 10f, Fonts.SEMIBOLD)

		(server.serverMOTD ?: "").split("\n").take(2).forEachIndexed { line, text ->
			McText.draw(nvg, text, textX, y + 14f + line * 9f, width - 40f, Color(170, 170, 170), 8f)
		}

		McText.draw(nvg, status, statusX, y + 3f, statusWidth + 1f, Color(170, 170, 170), 8f)
		drawPing(nvg, server.pingToServer, x + width - 14f, y + 3f)

		icons.draw(nvg, server.base64EncodedIconData, x, y, 32f)

		val overRow = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY < y + 34f

		if (overRow && mouseY in y.toInt()..(y + 11f).toInt()) {
			if (mouseX >= x + width - 14f) {
				tooltip = listOf(
					when {
						outdated -> I18n.format("multiplayer.status.client_out_of_date")
						server.pingToServer == -2L -> I18n.format("multiplayer.status.pinging")
						server.pingToServer < 0L -> I18n.format("multiplayer.status.no_connection")
						else -> "${server.pingToServer}ms"
					}
				)
			} else if (mouseX >= statusX) {
				server.playerList?.let { players -> tooltip = players.split("\n").map { it.replace(FORMATTING, "") } }
			}
		}

		if (overRow && mouseX < x + 32f) {
			nvg.drawRoundedRect(x, y, 32f, 32f, 4f, Color(0, 0, 0, 150))
			nvg.drawText(Lucide.Play, x + 17f, y + 10f, Color.WHITE, 12f, Fonts.LUCIDE)
			if (entry.index > 0) nvg.drawText(Lucide.ChevronUp, x + 3f, y + 3f, Color.WHITE, 11f, Fonts.LUCIDE)
			if (entry.index < (servers?.countServers() ?: 0) - 1) nvg.drawText(Lucide.ChevronDown, x + 3f, y + 18f, Color.WHITE, 11f, Fonts.LUCIDE)
		}
	}

	private fun drawPing(nvg: NanoVGManager, ping: Long, x: Float, y: Float) {
		val level = when {
			ping == -2L -> (System.currentTimeMillis() / 100 % 5).toInt() + 1
			ping < 0L -> 0
			ping < 150L -> 5
			ping < 300L -> 4
			ping < 600L -> 3
			ping < 1000L -> 2
			else -> 1
		}
		val active = when {
			ping == -2L -> Color(200, 200, 200)
			level >= 4 -> Color(85, 255, 85)
			level >= 2 -> Color(255, 200, 60)
			else -> Color(255, 85, 85)
		}
		val inactive = if (level == 0) Color(255, 85, 85, 140) else Color(255, 255, 255, 50)

		for (bar in 0 until 5) {
			val barHeight = 2f + bar * 1.5f
			nvg.drawRect(x + bar * 2.4f, y + 8f - barHeight, 1.6f, barHeight, if (bar < level) active else inactive)
		}
	}

	private fun connectSelected() {
		when (val entry = list.selected) {
			is Entry.Saved -> connect(entry.server)
			is Entry.Lan -> connect(ServerData(entry.server.serverMotd, entry.server.serverIpPort, true))
			else -> {}
		}
	}

	private fun connect(server: ServerData) {
		mc.displayGuiScreen(GuiFixConnecting(this, mc, server))
	}

	private fun directConnect() {
		val server = ServerData(I18n.format("selectServer.defaultName"), "", false)
		expectResult { confirmed -> if (confirmed) connect(server) else mc.displayGuiScreen(this) }
		mc.displayGuiScreen(GuiScreenServerList(this, server))
	}

	private fun addServer() {
		val server = ServerData(I18n.format("selectServer.defaultName"), "", false)

		expectResult { confirmed ->
			if (confirmed) {
				servers?.addServerData(server)
				servers?.saveServerList()
				list.selectedIndex = -1
			}
			mc.displayGuiScreen(this)
		}
		mc.displayGuiScreen(GuiScreenAddServer(this, server))
	}

	private fun edit() {
		val entry = list.selected as? Entry.Saved ?: return
		val original = entry.server
		val copy = ServerData(original.serverName, original.serverIP, false)
		copy.copyFrom(original)

		expectResult { confirmed ->
			if (confirmed) {
				original.copyFrom(copy)
				pinged.remove(original)
				servers?.saveServerList()
			}
			mc.displayGuiScreen(this)
		}
		mc.displayGuiScreen(GuiScreenAddServer(this, copy))
	}

	private fun delete() {
		val entry = list.selected as? Entry.Saved ?: return
		val warning = "'${entry.server.serverName}' ${I18n.format("selectServer.deleteWarning")}"

		confirm(I18n.format("selectServer.deleteQuestion"), warning, I18n.format("selectServer.deleteButton")) { confirmed ->
			if (confirmed) {
				servers?.removeServerData(entry.index)
				servers?.saveServerList()
				list.selectedIndex = -1
			}
			mc.displayGuiScreen(this)
		}
	}

	private fun move(from: Int, to: Int) {
		val saved = servers ?: return
		if (from !in 0 until saved.countServers() || to !in 0 until saved.countServers()) return

		saved.swapServers(from, to)
		saved.saveServerList()
		list.selectedIndex = to
		rebuildEntries()
		list.ensureSelectedVisible()
		updateButtons()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton == 0) {
			val click = list.click(mouseX, mouseY)
			if (click != null) {
				updateButtons()
				val entry = click.item

				if (entry is Entry.Saved && click.x < 32f) {
					when {
						click.x >= 16f -> connect(entry.server)
						click.y < 16f -> move(entry.index, entry.index - 1)
						else -> move(entry.index, entry.index + 1)
					}
					return
				}

				if (click.doubleClick) {
					connectSelected()
					return
				}
			}
		}
		super.mouseClicked(mouseX, mouseY, mouseButton)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		when (keyCode) {
			Keyboard.KEY_F5 -> mc.displayGuiScreen(MultiplayerScreen(parent))
			Keyboard.KEY_UP -> step(-1)
			Keyboard.KEY_DOWN -> step(1)
			Keyboard.KEY_RETURN, Keyboard.KEY_NUMPADENTER -> connectSelected()
			else -> super.keyTyped(typedChar, keyCode)
		}
	}

	private fun step(direction: Int) {
		val current = list.selectedIndex

		if (isShiftKeyDown()) {
			if (list.selected is Entry.Saved) move(current, current + direction)
			return
		}

		var next = current + direction
		if (entries.getOrNull(next) == Entry.Scanning) next += direction
		if (next !in entries.indices) return

		list.selectedIndex = next
		list.ensureSelectedVisible()
		updateButtons()
	}

	private companion object {
		const val PROTOCOL = 47
		val FORMATTING = Regex("\u00A7.")
		val PING_EXECUTOR = Executors.newFixedThreadPool(5) { task ->
			Thread(task, "Shindo Server Pinger").apply { isDaemon = true }
		}
	}
}
