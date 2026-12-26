package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.management.nanovg.NanoVGManager
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import net.minecraft.client.settings.GameSettings

class McOptionsScreen(parent: GuiScreen, private val gameSettings: GameSettings) : McScreen(parent) {

	override val title: String
		get() = I18n.format("options.title")

	override fun onInit() {
		TODO("Not yet implemented")
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		TODO("Not yet implemented")
	}
}