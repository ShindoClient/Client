package com.shindoclient.management.addon.context

import com.shindoclient.addon.api.AddonContext
import com.shindoclient.addon.api.ShindoGame
import com.shindoclient.addon.api.event.AddonEvent
import com.shindoclient.addon.api.event.EventBus
import com.shindoclient.addon.api.module.HudModule
import com.shindoclient.addon.api.module.Module
import com.shindoclient.management.addon.command.AddonCommandRegistry
import com.shindoclient.management.addon.module.AddonHudEntry
import com.shindoclient.management.addon.module.AddonModuleEntry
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

	fun commit(): List<AddonModuleEntry> {
		committed = true
		val entries = modules.map { module ->
			val onError: (Throwable) -> Unit = { logger.error("Module ${module.id()} failed", it) }
			if (module is HudModule) AddonHudEntry(id, module, onError) else AddonModuleEntry(id, module, onError)
		}
		commandRegistry.register(commands)
		return entries
	}

	fun post(event: AddonEvent) {
		events.post(event, errorSink)
		modules.forEach { if (it.isEnabled) it.events().post(event, errorSink) }
	}
}
