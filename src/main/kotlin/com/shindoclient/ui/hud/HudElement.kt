package com.shindoclient.ui.hud

import com.shindoclient.animation.simple.SimpleAnimation

/** Something that can be moved and resized in the HUD editor. */
interface HudElement {
	fun getX(): Int
	fun setX(x: Int)
	fun getY(): Int
	fun setY(y: Int)

	/** Scaled size. */
	fun getWidth(): Int
	fun getHeight(): Int

	/** Unscaled size. */
	fun setWidth(width: Int)
	fun setHeight(height: Int)

	fun getScale(): Float
	fun setScale(scale: Float)

	fun isDragging(): Boolean
	fun setDragging(dragging: Boolean)
	fun getDraggingX(): Int
	fun setDraggingX(draggingX: Int)
	fun getDraggingY(): Int
	fun setDraggingY(draggingY: Int)

	fun isToggled(): Boolean
	fun isHide(): Boolean
	fun toggle()

	/** Hover highlight in the editor. */
	fun getAnimation(): SimpleAnimation
}
