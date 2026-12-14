package com.shindoclient.management.notification

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventRenderNotification
import com.shindoclient.management.mods.impl.asyncscreenshot.AsyncScreenshots
import com.shindoclient.utils.buffer.ScreenAlpha
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.LinkedBlockingQueue

class NotificationHandler {

	private val MAX_VISIBLE_NOTIFICATIONS = 5
	private val STACK_SPACING = 6.0f

	private val notifications: LinkedBlockingQueue<Notification>
	private val activeNotifications = CopyOnWriteArrayList<Notification>()
	private val sharedScreenAlpha = ScreenAlpha()

	constructor(notifications: LinkedBlockingQueue<Notification>) {
		this.notifications = notifications
	}

	@EventTarget
	fun onRenderNotification(event: EventRenderNotification?) {
		if (AsyncScreenshots.isPendingCapture()) {
			return
		}

		var next: Notification?
		while ((notifications.poll().also { next = it }) != null) {
			next!!.show()
			activeNotifications.add(next)
		}

		activeNotifications.removeIf { n: Notification? -> !n!!.isShown() }

		// If too many stack at once (e.g. screenshot spam), smoothly dismiss the oldest ones
		var visibleCount = 0
		for (i in activeNotifications.indices.reversed()) {
			val n = activeNotifications[i]
			if (!n.isDismissing()) {
				visibleCount++
				if (visibleCount > MAX_VISIBLE_NOTIFICATIONS) {
					n.dismiss()
				}
			}
		}

		var offsetY = 0.0f
		for (n in activeNotifications) {
			n.draw(sharedScreenAlpha, offsetY)
			offsetY += n.getHeight() + STACK_SPACING
		}
	}

	fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int): Boolean {
		for (n in activeNotifications) {
			if (n.isShown() && n.mouseClicked(mouseX, mouseY, mouseButton)) {
				return true
			}
		}
		return false
	}

	fun hasThumbnail(file: File?): Boolean {
		if (file == null) {
			return false
		}
		for (n in activeNotifications) {
			if (n.isShown() && !n.isDismissing() && file == n.getThumbnail()) {
				return true
			}
		}
		return false
	}
}
