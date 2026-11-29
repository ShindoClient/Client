package com.shindoclient.management.notification

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import java.util.concurrent.LinkedBlockingQueue

class NotificationManager {
    private val notifications = LinkedBlockingQueue<Notification?>()

    init {
        Shindo.Companion.getInstance().getEventManager().register(NotificationHandler(notifications))
    }

    fun post(title: TranslateText, message: TranslateText, type: NotificationType?) {
        notifications.add(Notification(title, message, type))
    }

    fun post(title: String?, message: String?, type: NotificationType?) {
        notifications.add(Notification(title, message, type))
    }
}
