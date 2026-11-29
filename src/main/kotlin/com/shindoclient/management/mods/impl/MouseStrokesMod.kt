package com.shindoclient.management.mods.impl;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventNVG;
import com.shindoclient.events.impl.EventPlayerHeadRotation;
import com.shindoclient.events.impl.EventTick;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.HUDMod;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.util.MathHelper;

public class MouseStrokesMod extends HUDMod {

    private float mouseX, mouseY, lastMouseX, lastMouseY;

    public MouseStrokesMod() {
        super(Icons.CURSOR_HOVER_24, TranslateText.MOUSE_STROKES, TranslateText.MOUSE_STROKES_DESCRIPTION, "", false);
    }

    @EventTarget
    public void onRender2D(EventNVG event) {
        float calculatedMouseX = (lastMouseX + ((mouseX - lastMouseX) * event.getPartialTicks()));
        float calculatedMouseY = (lastMouseY + ((mouseY - lastMouseY) * event.getPartialTicks()));

        this.drawBackground(58, 58);
        this.drawRoundedRect(calculatedMouseX + 28 - 3.5F, calculatedMouseY + 28 - 3.5F, 9, 9, 9 / 2);

        this.setWidth(58);
        this.setHeight(58);
    }

    @EventTarget
    public void onPlayerHeadRotation(EventPlayerHeadRotation event) {
        mouseX += event.getYaw() / 40F;
        mouseY -= event.getPitch() / 40F;
        mouseX = MathHelper.clamp_float(mouseX, -18, 18);
        mouseY = MathHelper.clamp_float(mouseY, -18, 18);
    }

    @EventTarget
    public void onTick(EventTick event) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        mouseX *= 0.75F;
        mouseY *= 0.75F;
    }
}
