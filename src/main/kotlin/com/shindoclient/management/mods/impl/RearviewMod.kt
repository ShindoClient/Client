package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.*
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.mods.impl.rearview.RearviewCamera
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.TimerUtils

class RearviewMod: HUDMod(Lucide.ScanEye, TranslateText.REARVIEW, TranslateText.REARVIEW_DESCRIPTION, "", true) {

	private var rearviewCamera: RearviewCamera? = null
	private val timer = TimerUtils()

	private val rearviewWidthSetting = NumberSetting(TranslateText.WIDTH, this, 190.0, 10.0, 500.0, true)
	private val rearviewHeightSetting = NumberSetting(TranslateText.HEIGHT, this, 100.0, 10.0, 500.0, true)
	private val fpsSetting = NumberSetting(TranslateText.FPS, this, 60.0, 1.0, 120.0, true)
	private val fovSetting = NumberSetting(TranslateText.FOV, this, 70.0, 30.0, 120.0, true)
	private val lockCameraSetting = BooleanSetting(TranslateText.LOCK_CAMERA, this, true)
	private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)

	private fun getOrCreateCamera(): RearviewCamera? {
		if (rearviewCamera == null) {
			rearviewCamera = RearviewCamera()
		}
		return rearviewCamera
	}

	override fun onDisable() {
		super.onDisable()
		if (rearviewCamera != null) {
			val camera = rearviewCamera
			rearviewCamera = null
			mc.addScheduledTask(camera!!::dispose)
		}
	}

	@EventTarget
	fun onRenderTick(event: EventRenderTick?) {
		if (mc.theWorld != null) {
			if (timer.delay((1000 / fpsSetting.getValue()).toLong())) {
				getOrCreateCamera()!!.updateMirror()
				timer.reset()
			}
		}
	}

	@EventTarget
	fun onRender2D(event: EventNVG) {
		val camera: RearviewCamera = getOrCreateCamera()!!
		val width = (rearviewWidthSetting.getValueInt() * this.getScale()).toInt()
		val height = (rearviewHeightSetting.getValueInt() * this.getScale()).toInt()

		camera.setFov(fovSetting.getValueFloat())
		camera.setLockCamera(lockCameraSetting.isToggled())

		event.renderer().drawShadow(this.getX().toFloat(), this.getY().toFloat(), width.toFloat(), height.toFloat(), 6 * this.getScale())
		event.renderer().drawRoundedImage(camera.getTexture(), this.getX().toFloat(), (this.getY() + height).toFloat(), width.toFloat(), -height.toFloat(), 6 * this.getScale(), alphaSetting.getValueFloat())

		this.setWidth((width / this.getScale()).toInt())
		this.setHeight((height / this.getScale()).toInt())
	}

	@EventTarget
	fun onFireOverlay(event: EventFireOverlay) {
		if (rearviewCamera != null && rearviewCamera!!.isRecording()) {
			event.isCancelled = true
		}
	}

	@EventTarget
	fun onWaterOverlay(event: EventWaterOverlay) {
		if (rearviewCamera != null && rearviewCamera!!.isRecording()) {
			event.isCancelled = true
		}
	}

	@EventTarget
	fun onHurtCamera(event: EventHurtCamera) {
		if (rearviewCamera != null && rearviewCamera!!.isRecording()) {
			event.intensity = 0f
		}
	}

	@EventTarget
	fun onRenderPumpkinOverlay(event: EventRenderPumpkinOverlay) {
		if (rearviewCamera != null && rearviewCamera!!.isRecording()) {
			event.isCancelled = true
		}
	}
}
