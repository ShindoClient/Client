package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color

class McAddServerScreen(
	parent: GuiScreen,
	private val server: ServerData,
	private val onResult: (Boolean) -> Unit,
) : McScreen(parent) {

	private var name: String = server.serverName
	private var address: String = server.serverIP
	private var doneButton: McButton? = null

	override val title: String
		get() = I18n.format("addServer.title")

	override fun onInit() {
		field(width / 2 - 100, 66, 200, name, maxLength = 32) {
			name = it
			validate()
		}.setFocused(true)
		field(width / 2 - 100, 106, 200, address, maxLength = 128) {
			address = it
			validate()
		}

		lateinit var resourceButton: McButton
		resourceButton = button(resourceLabel(), width / 2 - 100, height / 4 + 72, 200) {
			val modes = ServerData.ServerResourceMode.entries.toTypedArray()
			server.resourceMode = modes[(server.resourceMode.ordinal + 1) % modes.size]
			resourceButton.label = resourceLabel()
		}

		doneButton = button(I18n.format("addServer.add"), width / 2 - 100, height / 4 + 114, 200) { done() }
		button(I18n.format("gui.cancel"), width / 2 - 100, height / 4 + 138, 200) { close() }
		validate()
	}

	private fun resourceLabel(): String = I18n.format("addServer.resourcePack") + ": " + server.resourceMode.motd.formattedText.replace(Regex("\u00A7."), "")

	private fun isValid(): Boolean = name.isNotEmpty() && address.isNotEmpty() && ' ' !in address && address.split(":").any { it.isNotEmpty() }

	private fun validate() {
		doneButton?.enabled = isValid()
	}

	private fun done() {
		if (!isValid()) return

		server.serverName = name
		server.serverIP = address
		onResult(true)
	}

	override fun close() {
		onResult(false)
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		val x = width / 2f - 100f
		nvg.drawText(I18n.format("addServer.enterName"), x, 53f, Color(170, 170, 170), 9f, Fonts.REGULAR)
		nvg.drawText(I18n.format("addServer.enterIp"), x, 93f, Color(170, 170, 170), 9f, Fonts.REGULAR)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) done() else super.keyTyped(typedChar, keyCode)
	}
}
