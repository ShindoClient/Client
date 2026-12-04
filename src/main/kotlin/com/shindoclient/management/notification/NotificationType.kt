package com.shindoclient.management.notification

import com.shindoclient.management.nanovg.font.lucide.Lucide

enum class NotificationType(val icon: String) {
	INFO(Lucide.INFO), WARNING(Lucide.ALERT_TRIANGLE), ERROR(Lucide.X_CIRCLE), SUCCESS(Lucide.CHECK), MUSIC(Lucide.MUSIC)
}
