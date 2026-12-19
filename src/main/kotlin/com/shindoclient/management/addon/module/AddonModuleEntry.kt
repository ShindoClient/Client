package com.shindoclient.management.addon.module

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.addon.api.module.Module
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.addon.setting.AddonSettingBinder
import com.shindoclient.management.mods.settings.Setting
import com.shindoclient.management.mods.settings.SettingOwner
import com.shindoclient.management.notification.NotificationType

open class AddonModuleEntry(
	addonId: String,
	val module: Module,
	private val onError: (Throwable) -> Unit,
) : SettingOwner {
	val key = "addon.$addonId.${module.id()}"

	private val settings = ArrayList<Setting>()
	private val animation = SimpleAnimation()
	private var toggled = false

	init {
		AddonSettingBinder.bind(this, key, module)
	}

	override fun registerSetting(setting: Setting) {
		settings.add(setting)
	}

	fun getSettings(): List<Setting> = settings

	fun getAnimation(): SimpleAnimation = animation

	fun isToggled() = toggled

	fun toggle() {
		setToggled(!toggled)
		getInstance().getModManager().playToggleSound(toggled)
	}

	open fun setToggled(value: Boolean) {
		var target = value

		if (target && !getInstance().getRestrictedMod().isAllowed(key)) {
			getInstance().getNotificationManager().post(module.name(), "Disabled due to serverside blacklist", NotificationType.INFO)
			target = false
		}

		toggled = target

		try {
			module.hostSetEnabled(target)
		} catch (t: Throwable) {
			onError(t)
		}
	}
}
