package com.shindoclient.events;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

import com.shindoclient.Shindo;
import com.shindoclient.logger.ShindoLogger;

public abstract class Event {

	private boolean cancelled;

	public Event call() {
		this.cancelled = false;
		Event.call(this);
		return this;
	}

	public boolean isCancelled() {
		return this.cancelled;
	}

	public void setCancelled(boolean cancelled) {
		this.cancelled = cancelled;
	}

	private static void call(Event event) {
		
		Shindo instance = Shindo.getInstance();
		EventManager eventManager = instance.getEventManager();
		List<Data> dataList = eventManager.get(event.getClass());
		
		if (dataList != null) {
			Object[] snapshot = dataList.toArray();

			for (Object entry : snapshot) {
				Data data = (Data) entry;

				try {
					data.invoke(event);
				} catch (IllegalAccessException | InvocationTargetException e) {
					ShindoLogger.error("Error on Event.class: ", e);
				}
			}
		}
	}
}
