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
	fun onSendChat(event: EventSendChat) {
		if (event.message.startsWith(".soarcmd") || event.message.startsWith(".glidecmd") || event.message.startsWith(".shindocmd")) {
			event.isCancelled = true

			val args: Array<String?> = event.message.split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

			if (args.size > 1) {
				for (c in commands) {
					if (args[1] == c.prefix) {
						if (event.message.startsWith(".soarcmd")) {
							c.onCommand(event.message.replace(".soarcmd ", "").replace(args[1] + " ", ""))
						} else if (event.message.startsWith(".glidecmd")) {
							c.onCommand(event.message.replace(".glidecmd ", "").replace(args[1] + " ", ""))
						} else if (event.message.startsWith(".shindocmd")) {
							c.onCommand(event.message.replace(".shindocmd ", "").replace(args[1] + " ", ""))
						}
					}
				}
			}
		}
	}


	fun getCommands(): ArrayList<Command> {
		return commands
	}
}