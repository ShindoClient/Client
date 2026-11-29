package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import net.minecraft.entity.passive.EntityHorse
import net.minecraft.entity.SharedMonsterAttributes
import com.shindoclient.events.EventTarget
import java.text.DecimalFormat

class HorseStatsMod : HUDMod(Icons.STATUS_24, TranslateText.HORSE_STATS, TranslateText.HORSE_STATS_DESCRIPTION, "", false) {
    private val df = DecimalFormat("0.0")

    @EventTarget fun onRender2D(event: EventNVG?) {
        var speed = "Speed: 0.0 b/s"
        var jump = "Jump: 0.0 Blocks"

        if (mc.objectMouseOver.entityHit is EntityHorse) {
            val horse = mc.objectMouseOver.entityHit as EntityHorse

            if (!mc.thePlayer.isRidingHorse()) {
                speed = "Speed: " + this.getHorseSpeedRounded(horse.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()) + " b/s"
                jump = "Jump: " + df.format(horse.getHorseJumpStrength() * 5.5) + " Blocks"
            }
        }

        this.drawBackground(95f, 28f)

        this.drawText(speed, 5.5f, 5.5f, 9f, getHudFont(1))
        this.drawText(jump, 5.5f, 15.5f, 9f, getHudFont(1))

        this.setWidth(95)
        this.setHeight(28)
    }

    private fun getHorseSpeedRounded(baseSpeed: Double): String? {
        val factor = 43.1703703704f

        val speed = (baseSpeed * factor).toFloat()

        return df.format(speed.toDouble())
    }
}
