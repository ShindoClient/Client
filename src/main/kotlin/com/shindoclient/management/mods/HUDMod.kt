package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.ui.hud.HudElement
import com.shindoclient.ui.hud.HudRenderer
import com.shindoclient.management.language.Translatable
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.io.File


open class HUDMod: Mod, HudElement {
	private var x: Int
	private var y: Int
	private var width: Int
	private var height: Int
	private var scale: Float

	private var draggingX: Int = 0
	private var draggingY: Int = 0

	private var dragging: Boolean = false
	private var draggable: Boolean


	constructor(icon: String, nameTranslate: Translatable, descriptionText: Translatable, alias: String, restricted: Boolean): super(icon, nameTranslate, descriptionText, ModCategory.HUD, alias, restricted) {

		this.x = 100
		this.y = 100
		this.width = 100
		this.height = 100
		this.scale = 1.0f
		this.draggable = true
	}

	fun save() {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.save()
	}

	fun restore() {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.restore()
	}

	fun scissor(addX: Float, addY: Float, width: Float, height: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.scissor(x + (addX * scale), y + (addY * scale), width * scale, height * scale)
	}

	fun drawPlayerHead(location: ResourceLocation?, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawPlayerHead(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
	}

	fun drawRoundedImage(texture: Int, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawRoundedImage(texture, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
	}

	fun drawRoundedImage(file: File, addX: Float, addY: Float, width: Float, height: Float, radius: Float, alpha: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawRoundedImage(file, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, alpha)
	}

	fun drawRoundedImage(file: File, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		drawRoundedImage(file, addX, addY, width, height, radius, 1.0f)
	}

	fun drawRoundedImage(location: ResourceLocation, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawRoundedImage(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
	}

	fun drawArc(addX: Float, addY: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float, color: Color) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawArc(x + (addX * scale), y + (addY * scale), radius * scale, startAngle, endAngle, strokeWidth * scale, color)
	}

	fun drawArc(addX: Float, addY: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float) {
		drawArc(addX, addY, radius, startAngle, endAngle, strokeWidth, this.getFontColor())
	}

	fun drawShadow(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawShadow(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
	}

	fun drawRect(addX: Float, addY: Float, width: Float, height: Float, color: Color) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		nvg.drawRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, color)
	}

	fun drawRect(addX: Float, addY: Float, width: Float, height: Float) {
		drawRect(addX, addY, width, height, this.getFontColor())
	}

	fun drawRoundedRect(addX: Float, addY: Float, width: Float, height: Float, radius: Float, color: Color) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()

		if (width < 0) {
			return
		}

		if (height < 0) {
			return
		}

		nvg.drawRoundedRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, color)
	}

	fun drawRoundedRect(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		drawRoundedRect(addX, addY, width, height, radius, this.getFontColor())
	}

	fun drawBackground(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
		HudRenderer.drawBackground(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius, scale)
	}

	fun drawBackground(width: Float, height: Float) {
		drawBackground(0f, 0f, width, height, 6 * scale)
	}

	fun drawBackground(addX: Float, addY: Float, width: Float, height: Float) {
		drawBackground(addX, addY, width, height, 6 * scale)
	}

	fun drawBackground(width: Float, height: Float, radius: Float) {
		drawBackground(0f, 0f, width, height, radius)
	}

	fun drawText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color) {
		HudRenderer.drawText(text!!, x.toFloat(), y.toFloat(), addX, addY, size, scale, font!!, color)
	}

	fun scale(addX: Float, addY: Float, width: Float, height: Float, nvgScale: Float) {
		val nvg = getInstance().getNanoVGManager()

		nvg.scale(x + (addX * scale), y + (addY * scale), width * scale, height * scale, nvgScale)
	}

	fun drawText(text: String?, addX: Float, addY: Float, size: Float, font: Font?) {
		drawText(text, addX, addY, size, font, getFontColor())
	}

	fun drawCenteredText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color?) {
		var addY = addY
		if (font === Fonts.MOJANGLES) {
			addY -= 1f
		}

		val nvg = getInstance().getNanoVGManager()
		val lastSize = size * scale

		nvg.drawCenteredText(text!!, x + (addX * scale), y + (addY * scale), color!!, lastSize, font!!)
	}

	fun drawCenteredText(text: String?, addX: Float, addY: Float, size: Float, font: Font?) {
		drawCenteredText(text, addX, addY, size, font, getFontColor())
	}

	fun getTextWidth(text: String, size: Float, font: Font): Float {
		val nvg = getInstance().getNanoVGManager()

		return nvg.getTextWidth(text, size, font)
	}

	fun getFontColor(alpha: Int): Color = HudRenderer.fontColor(alpha)

	fun getFontColor(): Color {
		return getFontColor(255)
	}

	fun isEditing(): Boolean {
		return mc.currentScreen is GuiEditHUD
	}

	override fun getX(): Int {
		return x
	}

	override fun setX(x: Int) {
		this.x = x
	}

	override fun getY(): Int {
		return y
	}

	override fun setY(y: Int) {
		this.y = y
	}

	override fun getDraggingX(): Int {
		return draggingX
	}

	override fun setDraggingX(draggingX: Int) {
		this.draggingX = draggingX
	}

	override fun getDraggingY(): Int {
		return draggingY
	}

	override fun setDraggingY(draggingY: Int) {
		this.draggingY = draggingY
	}

	override fun getWidth(): Int {
		return (width * scale).toInt()
	}

	override fun setWidth(width: Int) {
		this.width = width
	}

	override fun getHeight(): Int {
		return (height * scale).toInt()
	}

	override fun setHeight(height: Int) {
		this.height = height
	}

	override fun isDragging(): Boolean {
		return dragging
	}

	override fun setDragging(dragging: Boolean) {
		this.dragging = dragging
	}

	override fun getScale(): Float {
		return scale
	}

	override fun setScale(scale: Float) {
		if (scale !in 0.2..5.0) {
			if (scale > 5.0) {
				this.scale = 5.0f
			}

			if (scale < 0.2) {
				this.scale = 0.2f
			}

			return
		}

		this.scale = scale
	}

	fun isDraggable(): Boolean {
		return draggable
	}

	fun setDraggable(draggable: Boolean) {
		this.draggable = draggable
	}

	fun getHudFont(`in`: Int): Font = HudRenderer.font(`in`)
}
