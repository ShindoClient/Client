package com.shindoclient.events.impl;

import com.shindoclient.events.Event;

public class EventSendChat extends Event {

	private String message;
	
	public EventSendChat(String message) {
		this.message = message;
	}

	public String getMessage() {
		return message;
	}
}
