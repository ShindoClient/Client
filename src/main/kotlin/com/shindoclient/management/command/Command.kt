package com.shindoclient.management.command

import net.minecraft.client.Minecraft

open class Command(val prefix: String) {
	@JvmField val mc: Minecraft = Minecraft.getMinecraft()
	open fun onCommand(message: String) {}
}