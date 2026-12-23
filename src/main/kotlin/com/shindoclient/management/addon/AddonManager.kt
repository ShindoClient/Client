package com.shindoclient.management.addon

import com.google.gson.JsonObject
import com.shindoclient.Shindo
import com.shindoclient.addon.api.event.AddonEvent
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.addon.command.AddonCommandRegistry
import com.shindoclient.management.addon.context.ClientAddonContext
import com.shindoclient.management.addon.event.AddonEventBridge
import com.shindoclient.management.addon.loader.AddonJarLoader
import com.shindoclient.management.addon.loader.AddonIconExtractor
import com.shindoclient.management.addon.loader.AddonLinks
import com.shindoclient.management.addon.loader.AddonManifest
import com.shindoclient.management.addon.module.AddonHudEntry
import com.shindoclient.management.addon.profile.AddonProfileStore
import java.io.File

class AddonManager {
	private val addons = ArrayList<RegisteredAddon>()
	private val commands = AddonCommandRegistry()


	fun getAddons(): List<RegisteredAddon> = addons

	fun getHudElements(): List<AddonHudEntry> = entries().filterIsInstance<AddonHudEntry>()

	private fun entries() = addons.flatMap { it.modules }

	fun loadAll() {
		val instance = Shindo.getInstance()
		val fileManager = instance.getFileManager()
		val directory = fileManager.getAddonsDir()

		directory.listFiles { file -> file.isFile && file.name.endsWith(".jar") }
			.orEmpty()
			.sortedBy { it.name }
			.forEach(::load)

		instance.getEventManager().register(AddonEventBridge(this, commands))
		ShindoLogger.info("[ADDON] ${addons.size} addon(s) loaded")
	}

	private fun load(jar: File) {
		try {
			val manifest = AddonJarLoader.readManifest(jar)
			require(addons.none { it.id == manifest.id }) { "Another addon already uses the id '${manifest.id}'" }

			val loaded = AddonJarLoader.load(jar, manifest, AddonManager::class.java.classLoader)
			val context = ClientAddonContext(manifest.id!!, commands, File(Shindo.getInstance().getFileManager().getAddonsDir(), manifest.id))

			loaded.addon.onLoad(context)
			val modules = context.commit()

			addons.add(RegisteredAddon(loaded, context, modules, loadIcon(jar, manifest), AddonLinks.github(manifest.github)))
			ShindoLogger.info("[ADDON] Loaded ${manifest.name} ${manifest.version}")
		} catch (t: Throwable) {
			ShindoLogger.error("[ADDON] Failed to load ${jar.name}: ${t.message}")
			t.printStackTrace()
		}
	}

	private fun loadIcon(jar: File, manifest: AddonManifest): File? = try {
		AddonIconExtractor.extract(jar, manifest, File(Shindo.getInstance().getFileManager().getAddonsDir(), ".cache"))
	} catch (e: Exception) {
		ShindoLogger.warn("[ADDON] ${manifest.id}: ${e.message}, using the default icon")
		null
	}

	fun post(event: AddonEvent) {
		addons.forEach { it.context.post(event) }
	}

	fun disableAll() {
		entries().forEach { it.setToggled(false) }
	}

	fun enforceBlacklist() {
		val restricted = Shindo.getInstance().getRestrictedMod()
		entries().filter { it.isToggled() && !restricted.isAllowed(it.key) }.forEach { it.setToggled(false) }
	}

	fun writeProfile(): JsonObject = AddonProfileStore.write(addons)

	fun readProfile(json: JsonObject?) = AddonProfileStore.read(addons, json)

	fun shutdown() {
		addons.forEach {
			try {
				it.loaded.addon.onShutdown()
				it.loaded.classLoader.close()
			} catch (t: Throwable) {
				ShindoLogger.error("[ADDON] ${it.id} failed to shut down: $t")
			}
		}
	}
}
