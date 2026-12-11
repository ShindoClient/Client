package com.shindoclient.management.command

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.management.command.impl.ScreenshotCommand
import com.shindoclient.management.command.impl.TranslateCommand


class CommandManager {

	private val commands = ArrayList<Command>()

	init {
		commands.add(ScreenshotCommand())
		commands.add(TranslateCommand())

		getInstance().getEventManager().register(this)
	}

	@EventTarget
	fun EventSendChat.onSendChat() {
		if (this.message.startsWith(".shindocmd")) {
			this.isCancelled = true

			val args: Array<String?> = this.message.split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

			if (args.size > 1) {
				for (c in commands) {
					if (args[1] == c.prefix) {
						c.onCommand(this.message.replace(".shindocmd ", "").replace(args[1] + " ", ""))
					}
				}
			}
		}
	}

	fun getCommands(): ArrayList<Command> {
		return commands
	}
}