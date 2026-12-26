package com.shindoclient.gui.minecraft

import com.shindoclient.gui.gamemenus.backgrounds.BackgroundsHandler
import com.shindoclient.gui.minecraft.views.DisconnectedScreen
import com.shindoclient.gui.minecraft.views.MultiplayerScreen
import com.shindoclient.gui.minecraft.views.SingleplayerScreen
import com.shindoclient.injection.interfaces.IMixinGuiDisconnected
import com.shindoclient.injection.interfaces.IMixinGuiMultiplayer
import com.shindoclient.injection.interfaces.IMixinGuiSelectWorld
import net.minecraft.client.gui.GuiDisconnected
import net.minecraft.client.gui.GuiMultiplayer
import net.minecraft.client.gui.GuiScreen
import net.minecraft.client.gui.GuiSelectWorld

object ScreenManager {
	private val replacements = HashMap<Class<out GuiScreen>, (GuiScreen) -> GuiScreen>()

	val background: BackgroundsHandler by lazy { BackgroundsHandler() }

	init {
		register(GuiDisconnected::class.java) {
			val vanilla = it as IMixinGuiDisconnected
			DisconnectedScreen(vanilla.`client$getParentScreen`(), vanilla.`client$getReason`(), vanilla.`client$getMessage`())
		}
		register(GuiSelectWorld::class.java) { SingleplayerScreen((it as IMixinGuiSelectWorld).`client$getParentScreen`()) }
		register(GuiMultiplayer::class.java) { MultiplayerScreen((it as IMixinGuiMultiplayer).`client$getParentScreen`()) }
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
