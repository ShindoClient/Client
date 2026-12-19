package com.shindoclient.management.addon

import com.shindoclient.management.addon.context.ClientAddonContext
import com.shindoclient.management.addon.loader.LoadedAddon
import com.shindoclient.management.addon.module.AddonModuleEntry
import java.io.File
import java.net.URI

class RegisteredAddon(
	val loaded: LoadedAddon,
	val context: ClientAddonContext,
	val modules: List<AddonModuleEntry>,
	val icon: File?,
	val github: URI?,
) {
	val id: String = loaded.manifest.id!!
	val name: String = loaded.manifest.name!!
	val version: String = loaded.manifest.version!!
	val description: String = loaded.manifest.description.orEmpty()
	val author: String = loaded.manifest.authors.orEmpty().joinToString(", ").ifEmpty { "Unknown author" }
}
