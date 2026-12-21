package com.shindoclient.management.notification

import com.shindoclient.management.nanovg.font.Lucide

enum class NotificationType {
	INFO(Lucide.Info),
	WARNING(Lucide.CircleExclamationPoint),
	ERROR(Lucide.XCircle),
	SUCCESS(Lucide.CheckCircle2),
	MUSIC(Lucide.Music),
	UNAVAILABLE(Lucide.TriangleExclamationPoint);

	private val icon: String

	constructor(icon: String) {
		this.icon = icon
	}

	fun getIcon(): String {
		return icon
	}
}
