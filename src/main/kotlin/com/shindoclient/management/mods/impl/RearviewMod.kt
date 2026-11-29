package com.shindoclient.management.mods.impl

import com.shindoclient.utils.TimerUtils
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.mods.impl.rearview.RearviewCamera
import com.shindoclient.events.impl.EventRenderTick
import com.shindoclient.events.impl.EventFireOverlay
import com.shindoclient.events.impl.EventWaterOverlay
import com.shindoclient.events.impl.EventHurtCamera
import com.shindoclient.events.impl.EventRenderPumpkinOverlay
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting

class RearviewMod : HUDMod(Icons.EYE_TRACKING_24, TranslateText.REARVIEW, TranslateText.REARVIEW_DESCRIPTION, "", true) {
    private val rearviewCamera = RearviewCamera()
    private val timer = TimerUtils()

    private val rearviewWidthSetting = NumberSetting(TranslateText.WIDTH, this, 190.0, 10.0, 500.0, true)
    private val rearviewHeightSetting = NumberSetting(TranslateText.HEIGHT, this, 100.0, 10.0, 500.0, true)
    private val fpsSetting = NumberSetting(TranslateText.FPS, this, 60.0, 1.0, 120.0, true)
    private val fovSetting = NumberSetting(TranslateText.FOV, this, 70.0, 30.0, 120.0, true)
    private val lockCameraSetting = BooleanSetting(TranslateText.LOCK_CAMERA, this, true)
    private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)

    @EventTarget fun onRenderTick(event: EventRenderTick?) {
        if (mc.theWorld != null) {
            if (timer.delay((1000 / fpsSetting.getValue()).toLong())) {
                rearviewCamera.updateMirror()
                timer.reset()
            }
        }
    }

    @EventTarget fun onRender2D(event: EventNVG) {
        val width = (rearviewWidthSetting.getValueInt() * this.getScale()).toInt()
        val height = (rearviewHeightSetting.getValueInt() * this.getScale()).toInt()

        rearviewCamera.setFov(fovSetting.getValueFloat())
        rearviewCamera.setLockCamera(lockCameraSetting.isToggled())

        event.renderer().drawShadow(this.getX().toFloat(), this.getY().toFloat(), width.toFloat(), height.toFloat(), 6 * this.getScale())
        event.renderer().drawRoundedImage(rearviewCamera.getTexture(), this.getX()
            .toFloat(), (this.getY() + height).toFloat(), width.toFloat(), -height.toFloat(), 6 * this.getScale(), alphaSetting.getValueFloat())

        this.setWidth((width / this.getScale()).toInt())
        this.setHeight((height / this.getScale()).toInt())
    }

    @EventTarget fun onFireOverlay(event: EventFireOverlay) {
        if (rearviewCamera.isRecording()) {
            event.setCancelled(true)
        }
    }

    @EventTarget fun onWaterOverlay(event: EventWaterOverlay) {
        if (rearviewCamera.isRecording()) {
            event.setCancelled(true)
        }
    }

    @EventTarget fun onHurtCamera(event: EventHurtCamera) {
        if (rearviewCamera.isRecording()) {
            event.setIntensity(0f)
        }
    }

    @EventTarget fun onRenderPumpkinOverlay(event: EventRenderPumpkinOverlay) {
        if (rearviewCamera.isRecording()) {
            event.setCancelled(true)
        }
    }
}
