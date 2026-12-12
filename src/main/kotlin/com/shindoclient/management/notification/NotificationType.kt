package com.shindoclient.management.notification

import com.shindoclient.management.nanovg.font.lucide.Lucide

enum class NotificationType {
	INFO(Lucide.Info), WARNING(Lucide.AlertCircle), ERROR(Lucide.XCircle), SUCCESS(Lucide.CheckCircle2), MUSIC(Lucide.Music);

	private val icon: String

	constructor(icon: String) {
		this.icon = icon
	}

	fun getIcon(): String {
		return icon
	}
}
