package com.shindoclient.utils

import com.shindoclient.utils.ServerUtils.isInTablist
import net.minecraft.client.Minecraft
import net.minecraft.client.entity.AbstractClientPlayer

object TargetUtils {
    private var target: AbstractClientPlayer? = null
    private val mc: Minecraft = Minecraft.getMinecraft()
    private val timer = TimerUtils()

    fun onUpdate() {
        if (mc.objectMouseOver != null && mc.objectMouseOver.entityHit != null && mc.objectMouseOver.entityHit !== target) {
            if (mc.objectMouseOver.entityHit is AbstractClientPlayer && isInTablist(mc.objectMouseOver.entityHit)) {
                target = mc.objectMouseOver.entityHit as AbstractClientPlayer?
                timer.reset()
            }
        } else if (timer.delay(2500) && mc.objectMouseOver == null) {
            target = null
            timer.reset()
        }

        if (target != null) {
            if (target!!.isDead || mc.thePlayer.isDead) {
                target = null
            } else if (mc.thePlayer != null) {
                if (target!!.isInvisible || target!!.getDistanceToEntity(mc.thePlayer) > 12) {
                    target = null
                }
            }
        }
    }

    fun getTarget(): AbstractClientPlayer? {
        return target
    }
}