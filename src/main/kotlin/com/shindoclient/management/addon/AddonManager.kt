package com.shindoclient.management.addon

import com.shindoclient.Shindo
import com.shindoclient.addon.api.event.AddonEvent
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.addon.command.AddonCommandRegistry
import com.shindoclient.management.addon.context.ClientAddonContext
import com.shindoclient.management.addon.event.AddonEventBridge
import com.shindoclient.management.addon.loader.AddonJarLoader
import com.shindoclient.management.addon.loader.LoadedAddon
import java.io.File

class AddonManager(private val directory: File) {
	private val addons = ArrayList<LoadedAddon>()
	private val contexts = ArrayList<ClientAddonContext>()
	private val commands = AddonCommandRegistry()

	fun getAddons(): List<LoadedAddon> = addons

	fun loadAll() {
		if (!directory.isDirectory && !directory.mkdirs()) {
			ShindoLogger.error("Could not create addon directory $directory")
			return
		}

		directory.listFiles { file -> file.isFile && file.name.endsWith(".jar") }
			.orEmpty()
			.sortedBy { it.name }
			.forEach(::load)

		Shindo.getInstance().getEventManager().register(AddonEventBridge(this, commands))
		ShindoLogger.info("[ADDON] ${addons.size} addon(s) loaded")
	}

	private fun load(jar: File) {
		try {
			val manifest = AddonJarLoader.readManifest(jar)
			require(addons.none { it.manifest.id == manifest.id }) { "Another addon already uses the id '${manifest.id}'" }

			val loaded = AddonJarLoader.load(jar, manifest, AddonManager::class.java.classLoader)
			val context = ClientAddonContext(manifest.id!!, commands, File(directory, manifest.id))

			loaded.addon.onLoad(context)
			// Modules reach the mod menu only after onLoad succeeded, so a failing addon leaves nothing behind
			context.commit()

			addons.add(loaded)
			contexts.add(context)
			ShindoLogger.info("[ADDON] Loaded ${manifest.name} ${manifest.version}")
		} catch (t: Throwable) {
			// Throwable on purpose: a jar built against another API fails with NoSuchMethodError and friends
			ShindoLogger.error("[ADDON] Failed to load ${jar.name}: ${t.message}")
			t.printStackTrace()
		}
	}

	/** Delivers to global listeners and to the listeners of enabled modules. */
	fun post(event: AddonEvent) {
		contexts.forEach { it.post(event) }
	}

	fun shutdown() {
		addons.forEach {
			try {
				it.addon.onShutdown()
				it.classLoader.close()
			} catch (t: Throwable) {
				ShindoLogger.error("[ADDON] ${it.manifest.id} failed to shut down: $t")
			}
		}
	}
}
