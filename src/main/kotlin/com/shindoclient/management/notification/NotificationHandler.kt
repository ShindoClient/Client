package com.shindoclient.management.notification

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRenderNotification
import java.util.concurrent.LinkedBlockingQueue

class NotificationHandler {

	private var notifications: LinkedBlockingQueue<Notification>
	private var currentNotification: Notification? = null

	constructor(notifications: LinkedBlockingQueue<Notification>) {
		this.notifications = notifications
	}

	@EventTarget
	fun onRenderNotification(event: EventRenderNotification?) {
		if (currentNotification != null && !currentNotification!!.isShown()) {
			currentNotification = null
		}

		if (currentNotification == null && !notifications.isEmpty()) {
			currentNotification = notifications.poll()
			currentNotification!!.show()
		}

		if (currentNotification != null) {
			currentNotification!!.draw()
		}
	}
}
