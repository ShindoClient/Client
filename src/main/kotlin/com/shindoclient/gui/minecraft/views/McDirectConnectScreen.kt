package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color

class McDirectConnectScreen(parent: GuiScreen, private val onConnect: (String) -> Unit) : McScreen(parent) {

	private var address: String? = null
	private var connectButton: McButton? = null

	override val title: String
		get() = I18n.format("selectServer.direct")

	override fun onInit() {
		val current = address ?: mc.gameSettings.lastServer
		address = current

		connectButton = button(I18n.format("selectServer.select"), width / 2 - 100, height / 4 + 108, 200) { connect() }
		button(I18n.format("gui.cancel"), width / 2 - 100, height / 4 + 132, 200) { close() }

		field(width / 2 - 100, 116, 200, current, maxLength = 128) {
			address = it
			connectButton?.enabled = isValid()
		}.setFocused(true)
		connectButton?.enabled = isValid()
	}

	private fun isValid(): Boolean {
		val value = address.orEmpty()
		return value.isNotEmpty() && ' ' !in value && value.split(":").any { it.isNotEmpty() }
	}

	private fun connect() {
		if (isValid()) onConnect(address.orEmpty())
	}

	override fun onGuiClosed() {
		super.onGuiClosed()
		mc.gameSettings.lastServer = address.orEmpty()
		mc.gameSettings.saveOptions()
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		nvg.drawText(I18n.format("addServer.enterIp"), width / 2f - 100f, 103f, Color(170, 170, 170), 9f, Fonts.REGULAR)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) connect() else super.keyTyped(typedChar, keyCode)
	}
}
