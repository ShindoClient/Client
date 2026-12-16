package com.shindoclient.management.addon.context

import com.shindoclient.Shindo
import com.shindoclient.addon.api.AddonContext
import com.shindoclient.addon.api.ShindoGame
import com.shindoclient.addon.api.event.AddonEvent
import com.shindoclient.addon.api.event.EventBus
import com.shindoclient.addon.api.module.HudModule
import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.addon.command.AddonCommandRegistry
import com.shindoclient.management.addon.mod.AddonHudMod
import com.shindoclient.management.addon.mod.AddonMod
import java.io.File
import java.util.function.BiConsumer
import java.util.function.Consumer

class ClientAddonContext(
	private val id: String,
	private val commandRegistry: AddonCommandRegistry,
	private val directory: File,
) : AddonContext {
	private val events = EventBus()
	private val modules = ArrayList<Module>()
	private val commands = LinkedHashMap<String, (Array<String>) -> Unit>()
	private val game = ClientShindoGame()
	private val logger = ClientAddonLogger(id)
	private val errorSink = BiConsumer<String, Throwable> { message, cause -> logger.error(message, cause) }
	private var committed = false

	override fun addonId() = id
	override fun logger() = logger
	override fun game(): ShindoGame = game
	override fun events() = events
	override fun dataDir(): File = directory.apply { mkdirs() }

	override fun register(module: Module) {
		check(!committed) { "Modules can only be registered during onLoad" }
		require(modules.none { it.id() == module.id() }) { "Duplicate module id: ${module.id()}" }
		modules.add(module)
	}

	override fun registerCommand(name: String, handler: Consumer<Array<String>>) {
		check(!committed) { "Commands can only be registered during onLoad" }
		commands[name.lowercase()] = { handler.accept(it) }
	}

	/** Publishes what the addon registered to the client. */
	fun commit() {
		committed = true
		val modManager = Shindo.getInstance().getModManager()
		modules.forEach { module ->
			val onError: (Throwable) -> Unit = { logger.error("Module ${module.id()} failed", it) }
			val mod = if (module is HudModule) AddonHudMod(id, module, onError) else AddonMod(id, module, onError)
			modManager.getMods().add(mod)
		}
		commandRegistry.register(commands)
	}

	fun post(event: AddonEvent) {
		events.post(event, errorSink)
		modules.forEach { if (it.isEnabled) it.events().post(event, errorSink) }
	}
}
