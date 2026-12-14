package com.shindoclient.management.command.impl

import com.shindoclient.management.command.Command
import net.minecraft.util.ChatComponentText
import net.minecraft.util.EnumChatFormatting


class ScreenshotCommand: Command("screenshot") {

	 override fun onCommand(message: String) {
		mc.ingameGUI.chatGUI.printChatMessage(ChatComponentText(EnumChatFormatting.RED.toString() + "This command has been deprecated."))
		mc.ingameGUI.chatGUI.printChatMessage(ChatComponentText(EnumChatFormatting.WHITE.toString() + "Please use the screenshot notification or the screenshot viewer in the GlideMenu."))
	}
}