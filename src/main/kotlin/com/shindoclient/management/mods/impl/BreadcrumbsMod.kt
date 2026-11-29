package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.util.Vec3
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.utils.Render3DUtils
import com.shindoclient.events.impl.EventMotionUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.Color
import java.util.ArrayList

class BreadcrumbsMod : Mod(Icons.DATA_LINE_24, TranslateText.BREADCRUMBS, TranslateText.BREADCRUMBS_DESCRIPTION, ModCategory.RENDER, "playertrails", false) {
    private val path: MutableList<Vec3?> = ArrayList<Vec3?>()

    private val customColorSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
    private val colorSetting = ColorSetting(TranslateText.COLOR, this, Color.RED, false)

    private val timeoutSetting = BooleanSetting(TranslateText.TIMEOUT, this, true)
    private val timeSetting = NumberSetting(TranslateText.TIME, this, 15.0, 1.0, 150.0, true)

    @EventTarget fun onRender3D(event: EventRender3D?) {
        val currentColor: AccentColor = Shindo.Companion.getInstance().getColorManager().getCurrentColor()

        Render3DUtils.renderBreadCrumbs(path, if (customColorSetting.isToggled()) ColorUtils.applyAlpha(colorSetting.getColor(), 255) else currentColor.getInterpolateColor())
    }

    @EventTarget fun onMotionUpdate(event: EventMotionUpdate?) {
        if (mc.thePlayer.lastTickPosX != mc.thePlayer.posX || mc.thePlayer.lastTickPosY != mc.thePlayer.posY || mc.thePlayer.lastTickPosZ != mc.thePlayer.posZ) {
            path.add(Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ))
        }

        if (timeoutSetting.isToggled()) {
            while (path.size > timeSetting.getValueInt()) {
                path.removeAt(0)
            }
        }
    }
}
