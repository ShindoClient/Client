package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.management.mods.SimpleHUDMod
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import com.shindoclient.events.impl.EventDamageEntity
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.text.DecimalFormat

class ReachDisplayMod : SimpleHUDMod(Icons.ARROW_AUTOFIT_WIDTH_24, TranslateText.REACH_DISPLAY, TranslateText.REACH_DISPLAY_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    private val df = DecimalFormat("0.##")

    private var distance = 0.0
    private var hitTime: Long = -1

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    @EventTarget fun onDamageEntity(event: EventDamageEntity?) {
        if (mc.objectMouseOver != null && mc.objectMouseOver.hitVec != null && mc.objectMouseOver.typeOfHit == MovingObjectType.ENTITY) {
            distance = mc.objectMouseOver.hitVec.distanceTo(mc.thePlayer.getPositionEyes(1.0f))
            hitTime = System.currentTimeMillis()
        }
    }

    override fun getText(): String {
        if ((System.currentTimeMillis() - hitTime) > 5000) {
            distance = 0.0
        }

        if (distance == 0.0) {
            return "Hasn't attacked"
        } else {
            return df.format(distance) + " blocks"
        }
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.ACTIVITY else null
    }
}
