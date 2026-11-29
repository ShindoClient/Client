package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import net.minecraft.util.MathHelper
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventPlayerHeadRotation
import com.shindoclient.events.EventTarget

class MouseStrokesMod : HUDMod(Icons.CURSOR_HOVER_24, TranslateText.MOUSE_STROKES, TranslateText.MOUSE_STROKES_DESCRIPTION, "", false) {
    private var mouseX = 0f
    private var mouseY = 0f
    private var lastMouseX = 0f
    private var lastMouseY = 0f

    @EventTarget fun onRender2D(event: EventNVG) {
        val calculatedMouseX = (lastMouseX + ((mouseX - lastMouseX) * event.getPartialTicks()))
        val calculatedMouseY = (lastMouseY + ((mouseY - lastMouseY) * event.getPartialTicks()))

        this.drawBackground(58f, 58f)
        this.drawRoundedRect(calculatedMouseX + 28 - 3.5f, calculatedMouseY + 28 - 3.5f, 9f, 9f, (9 / 2).toFloat())

        this.setWidth(58)
        this.setHeight(58)
    }

    @EventTarget fun onPlayerHeadRotation(event: EventPlayerHeadRotation) {
        mouseX += event.getYaw() / 40f
        mouseY -= event.getPitch() / 40f
        mouseX = MathHelper.clamp_float(mouseX, -18f, 18f)
        mouseY = MathHelper.clamp_float(mouseY, -18f, 18f)
    }

    @EventTarget fun onTick(event: EventTick?) {
        lastMouseX = mouseX
        lastMouseY = mouseY
        mouseX *= 0.75f
        mouseY *= 0.75f
    }
}
