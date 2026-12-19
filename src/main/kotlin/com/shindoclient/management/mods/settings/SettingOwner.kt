package com.shindoclient.management.mods.settings

/** Anything that can have settings in a menu: client mods and addon modules. */
interface SettingOwner {
	fun registerSetting(setting: Setting)
}
