package com.shindoclient.management.addon.module

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.addon.api.module.HudModule
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.addon.hud.AddonHudCanvas
import com.shindoclient.ui.hud.HudElement

class AddonHudEntry(
	addonId: String,
	private val hudModule: HudModule,
	private val onRenderError: (Throwable) -> Unit,
) : AddonModuleEntry(addonId, hudModule, onRenderError), HudElement {
	private val canvas = AddonHudCanvas(this)
	private var failures = 0

	private var x = 100
	private var y = 100
	private var width = 100
	private var height = 100
	private var scale = 1.0f
	private var dragging = false
	private var draggingX = 0
	private var draggingY = 0

	override fun setToggled(value: Boolean) {
		failures = 0
		super.setToggled(value)

		val events = getInstance().getEventManager()
		if (isToggled()) events.register(this) else events.unregister(this)
	}

	@EventTarget
	fun onRender(event: EventNVG) {
		if (failures >= MAX_FAILURES) return
		try {
			hudModule.render(canvas, event.partialTicks)
			failures = 0
		} catch (t: Throwable) {
			// Rendering runs every frame: stop drawing instead of flooding the log
			if (++failures >= MAX_FAILURES) onRenderError(t)
		}
	}

	override fun getX() = x
	override fun setX(x: Int) {
		this.x = x
	}

	override fun getY() = y
	override fun setY(y: Int) {
		this.y = y
	}

	override fun getWidth() = (width * scale).toInt()
	override fun setWidth(width: Int) {
		this.width = width
	}

	override fun getHeight() = (height * scale).toInt()
	override fun setHeight(height: Int) {
		this.height = height
	}

	override fun getScale() = scale
	override fun setScale(scale: Float) {
		this.scale = scale.coerceIn(0.2f, 5.0f)
	}

	override fun isDragging() = dragging
	override fun setDragging(dragging: Boolean) {
		this.dragging = dragging
	}

	override fun getDraggingX() = draggingX
	override fun setDraggingX(draggingX: Int) {
		this.draggingX = draggingX
	}

	override fun getDraggingY() = draggingY
	override fun setDraggingY(draggingY: Int) {
		this.draggingY = draggingY
	}

	override fun isHide() = false

	private companion object {
		const val MAX_FAILURES = 10
	}
}
