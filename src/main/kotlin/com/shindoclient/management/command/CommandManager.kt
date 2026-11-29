package com.shindoclient.management.command;

import java.util.ArrayList;

import com.shindoclient.Shindo;
import com.shindoclient.management.command.impl.ScreenshotCommand;
import com.shindoclient.management.command.impl.TranslateCommand;
import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventSendChat;

public class CommandManager {

	private ArrayList<Command> commands = new ArrayList<Command>();
	
	public CommandManager() {
		
		commands.add(new ScreenshotCommand());
		commands.add(new TranslateCommand());
		
		Shindo.getInstance().getEventManager().register(this);
	}
	
	@EventTarget
	public void onSendChat(EventSendChat event) {
		
		if(event.getMessage().startsWith(".shindocmd")) {
			
			event.setCancelled(true);
			
			String[] args = event.getMessage().split(" ");
			
			if(args.length > 1) {
				for(Command c : commands) {
					if(args[1].equals(c.getPrefix())) {
						c.onCommand(event.getMessage().replace(".shindocmd ", "").replace(args[1] + " ", ""));
					}
				}
			}
		}
	}

	public ArrayList<Command> getCommands() {
		return commands;
	}
}
