package com.shindoclient.management.command

import com.shindoclient.Shindo
import com.shindoclient.events.impl.EventSendChat
import com.shindoclient.management.command.impl.ScreenshotCommand
import com.shindoclient.management.command.impl.TranslateCommand
import com.shindoclient.events.EventTarget
import java.util.ArrayList

class CommandManager {
    val commands: ArrayList<Command> = ArrayList<Command>()

    init {
        commands.add(ScreenshotCommand())
        commands.add(TranslateCommand())

        Shindo.Companion.getInstance().getEventManager().register(this)
    }

    @EventTarget fun onSendChat(event: EventSendChat) {
        if (event.getMessage().startsWith(".shindocmd")) {
            event.setCancelled(true)

            val args: Array<String?> = event.getMessage().split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()

            if (args.size > 1) {
                for (c in commands) {
                    if (args[1] == c.getPrefix()) {
                        c.onCommand(event.getMessage().replace(".shindocmd ", "").replace(args[1] + " ", ""))
                    }
                }
            }
        }
    }
}
