package com.shindoclient.management.notification

class NotificationButton {
	private var label: String
	private val action: Runnable
	private val dismissOnClick: Boolean

	private var x = 0f
	private var y: Float = 0f
	private var width: Float = 0f
	private var height: Float = 0f

	constructor(label: String, action: Runnable): this(label, action, true)

	constructor(label: String, action: Runnable, dismissOnClick: Boolean) {
		this.label = label
		this.action = action
		this.dismissOnClick = dismissOnClick
	}

	fun setBounds(x: Float, y: Float, width: Float, height: Float) {
		this.x = x
		this.y = y
		this.width = width
		this.height = height
	}

	fun isHovered(mouseX: Int, mouseY: Int): Boolean {
		return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height
	}

	fun getLabel(): String {
		return label
	}

	fun setLabel(label: String) {
		this.label = label
	}

	fun getAction(): Runnable {
		return action
	}

	fun isDismissOnClick(): Boolean {
		return dismissOnClick
	}
}