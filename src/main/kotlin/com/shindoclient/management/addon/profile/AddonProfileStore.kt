package com.shindoclient.management.addon.profile

import com.google.gson.JsonObject
import com.shindoclient.management.addon.RegisteredAddon
import com.shindoclient.management.addon.module.AddonHudEntry
import com.shindoclient.management.profile.SettingsSerializer
import com.shindoclient.utils.JsonUtils

object AddonProfileStore {

	fun write(addons: List<RegisteredAddon>): JsonObject {
		val root = JsonObject()

		for (addon in addons) {
			val addonJson = JsonObject()

			for (entry in addon.modules) {
				val json = JsonObject()
				json.addProperty("Toggle", entry.isToggled())

				if (entry is AddonHudEntry) {
					json.addProperty("X", entry.getX())
					json.addProperty("Y", entry.getY())
					json.addProperty("Scale", entry.getScale())
				}

				json.add("Settings", SettingsSerializer.write(entry.getSettings()))
				addonJson.add(entry.module.id(), json)
			}

			root.add(addon.id, addonJson)
		}

		return root
	}

	fun read(addons: List<RegisteredAddon>, root: JsonObject?) {
		if (root == null) return

		for (addon in addons) {
			val addonJson = JsonUtils.getObjectProperty(root, addon.id) ?: continue

			for (entry in addon.modules) {
				val json = JsonUtils.getObjectProperty(addonJson, entry.module.id()) ?: continue

				if (entry is AddonHudEntry) {
					entry.setX(JsonUtils.getIntProperty(json, "X", 100))
					entry.setY(JsonUtils.getIntProperty(json, "Y", 100))
					entry.setScale(JsonUtils.getFloatProperty(json, "Scale", 1f))
				}

				// Settings first, so onEnable already sees the saved values
				JsonUtils.getObjectProperty(json, "Settings")?.let { SettingsSerializer.read(entry.getSettings(), it) }
				entry.setToggled(JsonUtils.getBooleanProperty(json, "Toggle", false))
			}
		}
	}
}
