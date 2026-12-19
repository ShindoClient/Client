package com.shindoclient.management.addon.loader


/** Content of shindo.addon.json. Fields are nullable because Gson does not enforce Kotlin types. */
data class AddonManifest(
	val id: String? = null,
	val name: String? = null,
	val version: String? = null,
	val description: String? = null,
	val authors: List<String>? = null,
	val icon: String? = null,
	val github: String? = null,
	val main: String? = null,
	val api: Int = 0,
)
