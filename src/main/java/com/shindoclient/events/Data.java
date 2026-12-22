package com.shindoclient.events;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;

public class Data {

	public final Object source;
	public final Method target;
	public final byte priority;
	public final EventCallback<Event> callback;

	public Data(Object source, Method target, byte priority) {
		this.source = source;
		this.target = target;
		this.priority = priority;
		this.callback = null;
	}

	public Data(Object source, EventCallback<Event> callback, byte priority) {
		this.source = source;
		this.target = null;
		this.priority = priority;
		this.callback = callback;
	}

	public void invoke(Event event) throws IllegalAccessException, InvocationTargetException {
		if (callback == null) {
            if (target != null) {
                target.invoke(source, event);
            }
            return;
		}

		try {
			callback.handle(event);
		} catch (Throwable t) {
			throw new InvocationTargetException(t);
		}
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Data)) {
			return false;
		}
		Data other = (Data) obj;
		return Objects.equals(this.source, other.source) && Objects.equals(this.target, other.target);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.source, this.target);
	}
}
