package com.shindoclient.gui.minecraft.views

import com.shindoclient.gui.minecraft.McScreen
import com.shindoclient.gui.minecraft.comps.McButton
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiCreateFlatWorld
import net.minecraft.client.gui.GuiCreateWorld
import net.minecraft.client.gui.GuiCustomizeWorldScreen
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.resources.I18n
import net.minecraft.world.WorldSettings
import net.minecraft.world.WorldType
import net.minecraft.world.storage.WorldInfo
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.util.Random

class McCreateWorldScreen(parent: GuiScreen, source: WorldInfo? = null) : McScreen(parent) {

	private var name: String = source?.worldName ?: I18n.format("selectWorld.newWorld")
	private var seed: String = source?.seed?.toString() ?: ""
	private var gameMode = when {
		source == null -> Mode.SURVIVAL
		source.isHardcoreModeEnabled -> Mode.HARDCORE
		source.gameType == WorldSettings.GameType.CREATIVE -> Mode.CREATIVE
		else -> Mode.SURVIVAL
	}
	private var worldType: WorldType = source?.terrainType ?: WorldType.DEFAULT
	private var generatorOptions: String = source?.generatorOptions ?: ""
	private var structures = source?.isMapFeaturesEnabled ?: true
	private var cheats = source?.areCommandsAllowed() ?: false
	private var cheatsChosen = source != null
	private var bonusChest = false
	private var moreOptions = false
	private var launched = false
	private var createButton: McButton? = null

	override val title: String
		get() = I18n.format("selectWorld.create")

	override fun onInit() {
		val center = width / 2
		createButton = button(I18n.format("selectWorld.create"), center - 155, height - 28, 150) { create() }
		button(I18n.format("gui.cancel"), center + 5, height - 28, 150) { close() }
		createButton?.enabled = name.isNotEmpty()

		if (moreOptions) initOptions(center) else initGeneral(center)

		val toggleLabel = if (moreOptions) "gui.done" else "selectWorld.moreWorldOptions"
		button(I18n.format(toggleLabel), center - 75, 187, 150) {
			moreOptions = !moreOptions
			initGui()
		}
	}

	private fun initGeneral(center: Int) {
		field(center - 100, 60, 200, name) {
			name = it
			createButton?.enabled = it.isNotEmpty()
		}.setFocused(true)

		lateinit var modeButton: McButton
		lateinit var cheatsButton: McButton

		modeButton = button(modeLabel(), center - 75, 115, 150) {
			gameMode = Mode.values()[(gameMode.ordinal + 1) % Mode.values().size]
			if (!cheatsChosen) cheats = gameMode == Mode.CREATIVE
			if (gameMode == Mode.HARDCORE) {
				cheats = false
				bonusChest = false
			}
			modeButton.label = modeLabel()
			cheatsButton.label = toggle("selectWorld.allowCommands", cheats)
			cheatsButton.enabled = gameMode != Mode.HARDCORE
		}

		cheatsButton = button(toggle("selectWorld.allowCommands", cheats), center - 75, 151, 150) {
			cheats = !cheats
			cheatsChosen = true
			cheatsButton.label = toggle("selectWorld.allowCommands", cheats)
		}
		cheatsButton.enabled = gameMode != Mode.HARDCORE
	}

	private fun initOptions(center: Int) {
		field(center - 100, 60, 200, seed) { seed = it }.setFocused(true)

		lateinit var structuresButton: McButton
		structuresButton = button(toggle("selectWorld.mapFeatures", structures), center - 155, 100, 150) {
			structures = !structures
			structuresButton.label = toggle("selectWorld.mapFeatures", structures)
		}

		button(I18n.format("selectWorld.mapType") + " " + I18n.format(worldType.translateName), center + 5, 100, 150) {
			nextWorldType()
			initGui()
		}

		lateinit var bonusButton: McButton
		bonusButton = button(toggle("selectWorld.bonusItems", bonusChest), center - 155, 151, 150) {
			bonusChest = !bonusChest
			bonusButton.label = toggle("selectWorld.bonusItems", bonusChest)
		}
		bonusButton.enabled = gameMode != Mode.HARDCORE

		if (worldType == WorldType.FLAT || worldType == WorldType.CUSTOMIZED) {
			button(I18n.format("selectWorld.customizeType"), center + 5, 151, 150) { customize() }
		}
	}

	private fun modeLabel(): String = I18n.format("selectWorld.gameMode") + ": " + I18n.format("selectWorld.gameMode." + gameMode.id)

	private fun toggle(key: String, value: Boolean): String = I18n.format(key) + " " + I18n.format(if (value) "options.on" else "options.off")

	private fun nextWorldType() {
		val available = WorldType.worldTypes.filterNotNull().filter {
			it.canBeCreated && (it != WorldType.DEBUG_WORLD || isShiftKeyDown())
		}
		worldType = available[(available.indexOf(worldType) + 1) % available.size]
		generatorOptions = ""
	}

	private fun customize() {
		val bridge = OptionsBridge()
		bridge.chunkProviderSettingsJson = generatorOptions

		val editor = if (worldType == WorldType.FLAT) {
			GuiCreateFlatWorld(bridge, generatorOptions)
		} else {
			GuiCustomizeWorldScreen(bridge, generatorOptions)
		}
		mc.displayGuiScreen(editor)
	}

	private inner class OptionsBridge : GuiCreateWorld(this@McCreateWorldScreen) {
		override fun initGui() {
			generatorOptions = chunkProviderSettingsJson
			Minecraft.getMinecraft().displayGuiScreen(this@McCreateWorldScreen)
		}
	}

	private fun parseSeed(): Long {
		if (seed.isEmpty()) return Random().nextLong()
		val number = seed.toLongOrNull() ?: return seed.hashCode().toLong()
		return if (number != 0L) number else Random().nextLong()
	}

	private fun folderName(): String {
		var folder = name.trim().map { if (it in ILLEGAL_CHARACTERS) '_' else it }.joinToString("")
		if (folder.isEmpty()) folder = "World"
		if (RESERVED_NAMES.any { it.equals(folder, ignoreCase = true) }) folder = "_" + folder + "_"
		while (mc.saveLoader.getWorldInfo(folder) != null) folder += "-"
		return folder
	}

	private fun create() {
		if (launched || name.isEmpty()) return
		launched = true

		mc.displayGuiScreen(null)

		val hardcore = gameMode == Mode.HARDCORE
		val gameType = if (gameMode == Mode.CREATIVE) WorldSettings.GameType.CREATIVE else WorldSettings.GameType.SURVIVAL
		val settings = WorldSettings(parseSeed(), gameType, structures, hardcore, worldType)

		settings.setWorldName(generatorOptions)
		if (bonusChest && !hardcore) settings.enableBonusChest()
		if (cheats && !hardcore) settings.enableCommands()

		mc.launchIntegratedServer(folderName(), name.trim(), settings)
	}

	override fun renderContent(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
		val x = width / 2f - 100f
		val gray = Color(170, 170, 170)
		val label = if (moreOptions) "selectWorld.enterSeed" else "selectWorld.enterName"

		nvg.drawText(I18n.format(label), x, 47f, gray, 9f, Fonts.REGULAR)

		if (moreOptions) {
			nvg.drawText(I18n.format("selectWorld.seedInfo"), x, 85f, gray, 8f, Fonts.REGULAR)
		} else {
			nvg.drawText(I18n.format("selectWorld.resultFolder") + " " + name.trim(), x, 85f, gray, 8f, Fonts.REGULAR)
			val description = "selectWorld.gameMode." + gameMode.id + ".line"
			nvg.drawCenteredText(I18n.format(description + "1") + " " + I18n.format(description + "2"), width / 2f, 142f, gray, 8f, Fonts.REGULAR)
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) create() else super.keyTyped(typedChar, keyCode)
	}

	private enum class Mode(val id: String) {
		SURVIVAL("survival"),
		HARDCORE("hardcore"),
		CREATIVE("creative"),
	}

	private companion object {
		const val ILLEGAL_CHARACTERS = "./\\\"\n\r\t\u0000\u000C`?*<>|:"
		val RESERVED_NAMES = listOf("CON", "COM", "PRN", "AUX", "CLOCK$", "NUL") + (1..9).flatMap { listOf("COM$it", "LPT$it") }
	}
}
