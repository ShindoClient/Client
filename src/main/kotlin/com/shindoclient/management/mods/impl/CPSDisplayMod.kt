package com.shindoclient.management.mods.impl

import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.impl.EventClickMouse
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import org.lwjgl.input.Mouse
import java.util.ArrayList

class CPSDisplayMod : SimpleHUDMod(Icons.CURSOR_CLICK_24, TranslateText.CPS_DISPLAY, TranslateText.CPS_DISPLAY_DESCRIPTION, "", false) {
    private val leftPresses = ArrayList<Long?>()
    private val rightPresses = ArrayList<Long?>()

    private val rightClickSetting = BooleanSetting(TranslateText.RIGHT_CLICK, this, true)
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        this.draw()
    }

    @EventTarget fun onClickMouse(event: EventClickMouse) {
        if (Mouse.getEventButtonState()) {
            if (event.getButton() == 0) {
                leftPresses.add(System.currentTimeMillis())
            }

            if (event.getButton() == 1) {
                rightPresses.add(System.currentTimeMillis())
            }
        }
    }

    @EventTarget fun onTick(event: EventTick?) {
        leftPresses.removeIf { t: Long? -> System.currentTimeMillis() - t!! > 1000 }
        rightPresses.removeIf { t: Long? -> System.currentTimeMillis() - t!! > 1000 }
    }

    override fun getText(): String {
        return (if (rightClickSetting.isToggled()) leftPresses.size.toString() + " | " + rightPresses.size else leftPresses.size).toString() + " CPS"
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.MOUSE_POINTER else null
    }
}
