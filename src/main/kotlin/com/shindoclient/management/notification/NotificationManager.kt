package com.shindoclient.management.notification;

import java.util.concurrent.LinkedBlockingQueue;

import com.shindoclient.Shindo;
import com.shindoclient.management.language.TranslateText;

public class NotificationManager {

	private LinkedBlockingQueue<Notification> notifications = new LinkedBlockingQueue<Notification>();
	
	public NotificationManager() {
		Shindo.getInstance().getEventManager().register(new NotificationHandler(notifications));
	}
	
	public void post(TranslateText title, TranslateText message, NotificationType type) {
		notifications.add(new Notification(title, message, type));
	}
	public void post(String title, String message, NotificationType type) {
		notifications.add(new Notification(title, message, type));
	}
}
