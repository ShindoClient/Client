package com.shindoclient.management.language

/** A label of the mod menu. Implemented by [TranslateText] and by texts that only exist at runtime (addons). */
interface Translatable {
	fun getText(): String

	/** Stable identifier, used as the key in profile files. */
	fun getKey(): String
}
