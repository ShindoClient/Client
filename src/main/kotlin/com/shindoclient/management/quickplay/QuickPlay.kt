package com.shindoclient.management.quickplay

import net.minecraft.util.ResourceLocation


open class QuickPlay {
	private var commands: ArrayList<QuickPlayCommand> = ArrayList()

	private val name: String
	private val icon: ResourceLocation

	constructor(name: String, icon: ResourceLocation) {
		this.name = name
		this.icon = icon
		this.addCommands()
	}

	open fun addCommands() {}

	fun getName(): String {
		return name
	}

	fun getCommands(): ArrayList<QuickPlayCommand> {
		return commands
	}

	fun getIcon(): ResourceLocation {
		return icon
	}

	fun setCommands(commands: ArrayList<QuickPlayCommand>) {
		this.commands = commands
	}
}
