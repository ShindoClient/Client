package com.shindoclient.management.quickplay

class QuickPlayCommand {
	private val name: String
	private val command: String

	constructor(name: String, command: String) {
		this.name = name
		this.command = command
	}

	fun getName(): String {
		return name
	}

	fun getCommand(): String {
		return command
	}
}
