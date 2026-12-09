package com.shindoclient.events;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class EventManager {

	private final Map<Class<?>, ArrayHelper<Data>> REGISTRY_MAP = new HashMap<Class<?>, ArrayHelper<Data>>();

	public void register(Object o) {

		for (Method method : o.getClass().getDeclaredMethods()) {
			if (!isMethodBad(method)) {
				register(method, o);
			}
		}
	}

	public void register(Object o, Class<? extends Event> clazz) {
		for (Method method : o.getClass().getDeclaredMethods()) {
			if (!isMethodBad(method, clazz)) {
				register(method, o);
			}
		}
	}

	@SuppressWarnings("unchecked")
	public <T extends Event> Data register(Object owner, Class<T> type, byte priority, EventCallback<? super T> callback) {
		Data data = new Data(owner, (EventCallback<Event>) callback, priority);
		add(type, data);
		return data;
	}

	private void register(Method method, Object o) {
		Class<?> clazz = method.getParameterTypes()[0];
		final Data methodData = new Data(o, method, method.getAnnotation(EventTarget.class).value());

		if (!methodData.target.isAccessible()) {
			methodData.target.setAccessible(true);
		}

		add(clazz, methodData);
	}

	@SuppressWarnings("unchecked")
	private void add(Class<?> clazz, final Data methodData) {
		if (REGISTRY_MAP.containsKey(clazz)) {
			if (!REGISTRY_MAP.get(clazz).contains(methodData)) {
				REGISTRY_MAP.get(clazz).add(methodData);
				sortListValue((Class<? extends Event>) clazz);
			}
		} else {
			REGISTRY_MAP.put((Class<? extends Event>) clazz, new ArrayHelper<Data>() {
				{
					this.add(methodData);
				}
			});
		}
	}

	public void unregister(final Object o) {

		for (ArrayHelper<Data> flexibalArray : REGISTRY_MAP.values()) {
			removeFrom(flexibalArray, o);
		}

		cleanMap(true);
	}

	public void unregister(final Object o, final Class<? extends Event> clazz) {
		if (REGISTRY_MAP.containsKey(clazz)) {
			removeFrom(REGISTRY_MAP.get(clazz), o);

			cleanMap(true);
		}
	}

	public void unregisterHandler(final Data data) {

		for (ArrayHelper<Data> flexibalArray : REGISTRY_MAP.values()) {
			flexibalArray.remove(data);
		}

		cleanMap(true);
	}

	private void removeFrom(ArrayHelper<Data> list, Object o) {
		List<Data> matches = new ArrayList<Data>();

		for (Data methodData : list) {
			if (methodData.source.equals(o)) {
				matches.add(methodData);
			}
		}

		for (Data methodData : matches) {
			list.remove(methodData);
		}
	}

	public void cleanMap(boolean b) {

		Iterator<Entry<Class<?>, ArrayHelper<Data>>> iterator = REGISTRY_MAP.entrySet().iterator();

		while (iterator.hasNext()) {
			if (!b || iterator.next().getValue().isEmpty()) {
				iterator.remove();
			}
		}
	}

	public void removeEnty(Class<? extends Event> clazz) {

		Iterator<Entry<Class<?>, ArrayHelper<Data>>> iterator = REGISTRY_MAP.entrySet().iterator();

		while (iterator.hasNext()) {
			if (iterator.next().getKey().equals(clazz)) {
				iterator.remove();
				break;
			}
		}
	}

	private void sortListValue(Class<? extends Event> clazz) {

		ArrayHelper<Data> flexibleArray = new ArrayHelper<Data>();

		for (byte b : Priority.VALUE_ARRAY) {
			for (Data methodData : REGISTRY_MAP.get(clazz)) {
				if (methodData.priority == b) {
					flexibleArray.add(methodData);
				}
			}
		}

		REGISTRY_MAP.put(clazz, flexibleArray);
	}

	private boolean isMethodBad(final Method method) {
		return method.getParameterTypes().length != 1 || !method.isAnnotationPresent(EventTarget.class);
	}

	private boolean isMethodBad(Method method, Class<? extends Event> clazz) {
		return isMethodBad(method) || method.getParameterTypes()[0].equals(clazz);
	}

	public ArrayHelper<Data> get(final Class<? extends Event> clazz) {
		return REGISTRY_MAP.get(clazz);
	}

	public void shutdown() {
		REGISTRY_MAP.clear();
	}

}
