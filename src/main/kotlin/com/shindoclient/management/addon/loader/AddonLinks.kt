package com.shindoclient.management.addon.loader

import java.net.URI

/** Validates links that come from addon manifests before the client offers to open them. */
object AddonLinks {
	/** @return the link only if it is an https page on github.com. */
	fun github(value: String?): URI? {
		val uri = try {
			URI(value ?: return null)
		} catch (e: Exception) {
			return null
		}

		val valid = uri.scheme == "https" && uri.host == "github.com" && uri.userInfo == null && uri.port == -1 &&
			!uri.path.isNullOrBlank() && uri.path != "/"

		return uri.takeIf { valid }
	}
}
