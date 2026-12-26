package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color

class McRenameWorldScreen(parent: GuiScreen, private val folder: String) : McScreen(parent) {

	private var name: String? = null
	private var confirmButton: McButton? = null

	override val title: String
		get() = I18n.format("selectWorld.renameTitle")

	override fun onInit() {
		val current = name ?: mc.saveLoader.getWorldInfo(folder)?.worldName ?: folder
		name = current

		confirmButton = button(I18n.format("selectWorld.renameButton"), width / 2 - 100, height / 4 + 108, 200) { rename() }
		button(I18n.format("gui.cancel"), width / 2 - 100, height / 4 + 132, 200) { close() }

		field(width / 2 - 100, 60, 200, current) {
			name = it
			confirmButton?.enabled = it.trim().isNotEmpty()
		}.setFocused(true)
		confirmButton?.enabled = current.trim().isNotEmpty()
	}

	private fun rename() {
		val newName = name?.trim().orEmpty()
		if (newName.isEmpty()) return

		mc.saveLoader.renameWorld(folder, newName)
		close()
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		nvg.drawText(I18n.format("selectWorld.enterName"), width / 2f - 100f, 47f, Color(170, 170, 170), 9f, Fonts.REGULAR)
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) rename() else super.keyTyped(typedChar, keyCode)
	}
}
