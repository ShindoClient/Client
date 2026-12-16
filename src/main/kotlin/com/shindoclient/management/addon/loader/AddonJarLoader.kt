package com.shindoclient.management.addon.loader

import com.google.gson.Gson
import com.shindoclient.addon.api.AddonApi
import com.shindoclient.addon.api.ShindoAddon
import java.io.File
import java.net.URLClassLoader
import java.util.jar.JarFile

/** Reads and instantiates addon jars. Has no dependency on the game. */
object AddonJarLoader {
	const val MANIFEST = "shindo.addon.json"
	private val ID = Regex("[a-z0-9_-]+")

	fun readManifest(jar: File): AddonManifest {
		JarFile(jar).use { file ->
			val entry = requireNotNull(file.getJarEntry(MANIFEST)) { "Missing $MANIFEST" }
			val manifest = file.getInputStream(entry).reader(Charsets.UTF_8).use { Gson().fromJson(it, AddonManifest::class.java) }
			requireNotNull(manifest) { "Empty $MANIFEST" }
			require(manifest.id?.matches(ID) == true) { "'id' must match ${ID.pattern}" }
			require(!manifest.name.isNullOrBlank()) { "'name' is required" }
			require(!manifest.version.isNullOrBlank()) { "'version' is required" }
			require(!manifest.main.isNullOrBlank()) { "'main' is required" }
			require(manifest.api in 1..AddonApi.VERSION) {
				"Requires addon API ${manifest.api}, this client provides ${AddonApi.VERSION}"
			}
			return manifest
		}
	}

	fun load(jar: File, manifest: AddonManifest, parent: ClassLoader): LoadedAddon {
		// One loader per addon: addons cannot clash with each other, and the parent supplies API and stdlib
		val loader = URLClassLoader(arrayOf(jar.toURI().toURL()), parent)
		try {
			val type = Class.forName(manifest.main, true, loader)
			require(ShindoAddon::class.java.isAssignableFrom(type)) { "${manifest.main} does not extend ShindoAddon" }
			val addon = type.getDeclaredConstructor().newInstance() as ShindoAddon
			return LoadedAddon(manifest, addon, loader)
		} catch (t: Throwable) {
			loader.close()
			throw t
		}
	}
}
