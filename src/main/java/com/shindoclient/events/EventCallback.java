package com.shindoclient.events;

public interface EventCallback<T extends Event> {
	void handle(T event);
}
