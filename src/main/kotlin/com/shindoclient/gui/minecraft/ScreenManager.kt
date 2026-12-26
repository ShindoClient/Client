package com.shindoclient.gui.minecraft

import com.shindoclient.gui.gamemenus.backgrounds.BackgroundsHandler
import com.shindoclient.gui.minecraft.views.McDisconnectedScreen
import com.shindoclient.gui.minecraft.views.McMultiplayerScreen
import com.shindoclient.gui.minecraft.views.McOptionsScreen
import com.shindoclient.gui.minecraft.views.McSingleplayerScreen
import com.shindoclient.injection.interfaces.gui.IMixinGuiDisconnected
import com.shindoclient.injection.interfaces.gui.IMixinGuiMultiplayer
import com.shindoclient.injection.interfaces.gui.IMixinGuiOptions
import com.shindoclient.injection.interfaces.gui.IMixinGuiSelectWorld
import net.minecraft.client.gui.GuiDisconnected
import net.minecraft.client.gui.GuiMultiplayer
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiSelectWorld

object ScreenManager {
	private val replacements = HashMap<Class<out GuiScreen>, (GuiScreen) -> GuiScreen>()

	val background: BackgroundsHandler by lazy { BackgroundsHandler() }

	init {
		register(GuiDisconnected::class.java) {
			val vanilla = it as IMixinGuiDisconnected
			McDisconnectedScreen(vanilla.`client$getParentScreen`(), vanilla.`client$getReason`(), vanilla.`client$getMessage`())
		}
		register(GuiSelectWorld::class.java) { McSingleplayerScreen((it as IMixinGuiSelectWorld).`client$getParentScreen`()) }
		register(GuiMultiplayer::class.java) { McMultiplayerScreen((it as IMixinGuiMultiplayer).`client$getParentScreen`()) }
		//register(GuiOptions::class.java) { McOptionsScreen((it as IMixinGuiOptions).`client$getParentScreen`(), (it as IMixinGuiOptions).`client$getGameSettingsObject`() ) }
	}

	@Suppress("UNCHECKED_CAST")
	fun <T : GuiScreen> register(vanilla: Class<T>, factory: (T) -> GuiScreen) {
		replacements[vanilla] = factory as (GuiScreen) -> GuiScreen
	}

	fun unregister(vanilla: Class<out GuiScreen>) {
		replacements.remove(vanilla)
	}

	@JvmStatic
	fun resolve(screen: GuiScreen?): GuiScreen? {
		if (screen == null) return null
		return replacements[screen.javaClass]?.invoke(screen) ?: screen
	}
}
