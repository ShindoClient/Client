package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.render.RenderUtils
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import com.shindoclient.events.EventTarget

class InventoryDisplayMod : HUDMod(Icons.SLIDE_GRID_24, TranslateText.INVENTORY_DISPLAY, TranslateText.INVENTORY_DISPLAY_DESCRIPTION, "", false) {
    @EventTarget fun onRender2D(event: EventRender2D?) {
        var startX = this.getX() + 6
        var startY = this.getY() + 22
        var index = 0

        GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getScale())

        for (i in 9..35) {
            val slot = mc.thePlayer.inventory.mainInventory[i]

            if (slot == null) {
                startX += 20
                index += 1

                if (index > 8) {
                    index = 0
                    startY += 20
                    startX = this.getX() + 4
                }

                continue
            }

            RenderUtils.drawItemStack(slot, startX, startY)

            startX += 20
            index += 1
            if (index > 8) {
                index = 0
                startY += 20
                startX = this.getX() + 6
            }
        }

        GlUtils.stopScale()
    }

    @EventTarget private fun drawNanoVG(event: EventNVG?) {
        this.drawBackground(188f, 82f)
        this.drawText("Inventory", 5.5f, 6f, 10.5f, getHudFont(1))
        this.drawRect(0f, 17.5f, 188f, 1f)

        this.setWidth(188)
        this.setHeight(82)
    }
}
