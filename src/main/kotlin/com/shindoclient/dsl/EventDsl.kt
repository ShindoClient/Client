package com.shindoclient.dsl

import com.shindoclient.events.Data
import com.shindoclient.events.Event
import com.shindoclient.events.EventCallback
import com.shindoclient.events.EventManager
import com.shindoclient.events.Priority

inline fun <reified T: Event> EventManager.listen(
	owner: Any,
	priority: Byte = Priority.THIRD,
	noinline handler: T.() -> Unit,
): Data = register(owner, T::class.java, priority, EventCallback<T> { it.handler() })

inline fun <reified T: Event> EventManager.listen(
	priority: Byte = Priority.THIRD,
	noinline handler: T.() -> Unit,
): Data = listen(Any(), priority, handler)

inline fun <reified T: Event> EventManager.listenOnce(
	priority: Byte = Priority.THIRD,
	noinline handler: T.() -> Unit,
): Data {
	lateinit var data: Data
	data = listen<T>(priority) {
		unregisterHandler(data)
		handler()
	}
	return data
}
