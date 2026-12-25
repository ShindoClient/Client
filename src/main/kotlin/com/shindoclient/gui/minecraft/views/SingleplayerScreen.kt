package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.gui.minecraft.comps.McList
import com.shindoclient.gui.minecraft.comps.McText
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.gui.GuiCreateWorld
import net.minecraft.client.gui.GuiErrorScreen
import net.minecraft.client.gui.GuiRenameWorld
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import net.minecraft.world.storage.SaveFormatComparator
import java.awt.Color
import java.text.SimpleDateFormat
import java.util.Date

class SingleplayerScreen(parent: GuiScreen?) : McScreen(parent) {

	private var worlds: List<SaveFormatComparator> = emptyList()
	private val dateFormat = SimpleDateFormat()
	private var loading = false

	private val list = McList({ worlds }) { nvg, world, x, y, width, _, _ -> drawWorld(nvg, world, x, y, width) }

	private var worldButtons: List<McButton> = emptyList()

	override val title: String
		get() = I18n.format("selectWorld.title")

	override fun onInit() {
		if (!loadWorlds()) return

		list.setBounds(width, 32, height - 64, 220)

		val center = width / 2
		val select = button(I18n.format("selectWorld.select"), center - 154, height - 52, 150) { play() }
		button(I18n.format("selectWorld.create"), center + 4, height - 52, 150) { mc.displayGuiScreen(GuiCreateWorld(this)) }
		val rename = button(I18n.format("selectWorld.rename"), center - 154, height - 28, 72) { rename() }
		val delete = button(I18n.format("selectWorld.delete"), center - 76, height - 28, 72) { delete() }
		val recreate = button(I18n.format("selectWorld.recreate"), center + 4, height - 28, 72) { recreate() }
		button(I18n.format("gui.cancel"), center + 82, height - 28, 72) { close() }

		worldButtons = listOf(select, rename, delete, recreate)
		updateButtons()
	}

	private fun loadWorlds(): Boolean {
		return try {
			worlds = mc.saveLoader.saveList.sorted()
			if (list.selectedIndex >= worlds.size) list.selectedIndex = -1
			true
		} catch (exception: Exception) {
			ShindoLogger.error("Couldn't load level list", exception)
			mc.displayGuiScreen(GuiErrorScreen("Unable to load worlds", exception.message ?: ""))
			false
		}
	}

	private fun updateButtons() {
		val hasSelection = list.selected != null
		worldButtons.forEach { it.enabled = hasSelection }
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		list.render(nvg, mouseX, mouseY)
	}

	private fun displayName(world: SaveFormatComparator): String {
		val name = world.displayName
		return if (name.isNullOrEmpty()) "${I18n.format("selectWorld.world")} ${worlds.indexOf(world) + 1}" else name
	}

	private fun drawWorld(nvg: NanoVGManager, world: SaveFormatComparator, x: Float, y: Float, width: Float) {
		val textWidth = width - 8f
		val folder = "${world.fileName} (${dateFormat.format(Date(world.lastTimePlayed))})"

		val info = if (world.requiresConversion()) {
			I18n.format("selectWorld.conversion")
		} else {
			buildString {
				if (world.isHardcoreModeEnabled) {
					append("\u00A74").append(I18n.format("gameMode.hardcore")).append("\u00A7r")
				} else {
					append(I18n.format("gameMode." + world.enumGameType.getName()))
				}
				if (world.cheatsEnabled) append(", ").append(I18n.format("selectWorld.cheats"))
			}
		}

		nvg.drawText(nvg.getLimitText(displayName(world), 10f, Fonts.SEMIBOLD, textWidth - 8f), x + 4f, y + 3f, Color.WHITE, 10f, Fonts.SEMIBOLD)
		McText.draw(nvg, folder, x + 4f, y + 14f, textWidth, Color(170, 170, 170), 8f)
		McText.draw(nvg, info, x + 4f, y + 23f, textWidth, Color(170, 170, 170), 8f)
	}

	private fun play() {
		val world = list.selected ?: return
		val folder = world.fileName ?: "World${list.selectedIndex}"
		val name = displayName(world)

		mc.displayGuiScreen(null)

		if (loading) return
		loading = true

		if (mc.saveLoader.canLoadWorld(folder)) {
			mc.launchIntegratedServer(folder, name, null)
		}
	}

	private fun rename() {
		val world = list.selected ?: return
		mc.displayGuiScreen(GuiRenameWorld(this, world.fileName))
	}

	private fun delete() {
		val world = list.selected ?: return
		val warning = "'${displayName(world)}' ${I18n.format("selectWorld.deleteWarning")}"

		confirm(I18n.format("selectWorld.deleteQuestion"), warning, I18n.format("selectWorld.deleteButton")) { confirmed ->
			if (confirmed) {
				mc.saveLoader.flushCache()
				mc.saveLoader.deleteWorldDirectory(world.fileName)
				list.selectedIndex = -1
			}
			mc.displayGuiScreen(this)
		}
	}

	private fun recreate() {
		val world = list.selected ?: return
		val createWorld = GuiCreateWorld(this)
		val handler = mc.saveLoader.getSaveLoader(world.fileName, false)
		val info = handler.loadWorldInfo()

		handler.flush()
		createWorld.recreateFromExistingWorld(info)
		mc.displayGuiScreen(createWorld)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (mouseButton == 0) {
			val click = list.click(mouseX, mouseY)
			if (click != null) {
				updateButtons()
				if (click.doubleClick) {
					play()
					return
				}
			}
		}
		super.mouseClicked(mouseX, mouseY, mouseButton)
	}
}
