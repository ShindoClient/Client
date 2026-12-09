package com.shindoclient.events

inline fun <reified T : Event> EventManager.listen(
    owner: Any,
    priority: Byte = Priority.THIRD,
    noinline handler: T.() -> Unit
): Data = register(owner, T::class.java, priority, EventCallback<T> { it.handler() })

inline fun <reified T : Event> EventManager.listen(
    priority: Byte = Priority.THIRD,
    noinline handler: T.() -> Unit
): Data = listen(Any(), priority, handler)

inline fun <reified T : Event> EventManager.listenOnce(
    priority: Byte = Priority.THIRD,
    noinline handler: T.() -> Unit
): Data {
    lateinit var data: Data
    data = listen<T>(priority) {
        unregisterHandler(data)
        handler()
    }
    return data
}
