package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.EventTarget

class PlayerListMod : HUDMod(Icons.APPS_LIST_24, TranslateText.PLAYER_LIST, TranslateText.PLAYER_LIST_DESCRIPTION, "", false) {
    private val maxSetting = NumberSetting(TranslateText.MAX, this, 16.0, 1.0, 100.0, true)

    private var index = 0
    private var maxName = 0f

    @EventTarget fun onRender2D(event: EventNVG?) {
        var prevIndex = 0
        var offsetY = 23

        this.drawBackground(maxName, (index * 15) + 24.5f)
        this.drawText("Player List", 5.5f, 6f, 10.5f, getHudFont(1))
        this.drawRect(0f, 18f, maxName, 1f)

        for (playerInfo in mc.getNetHandler().getPlayerInfoMap()) {
            if (playerInfo != null && playerInfo.getGameProfile() != null) {
                val name = playerInfo.getGameProfile().getName()

                if (this.getTextWidth(name, 9f, getHudFont(2)) + 26 > maxName) {
                    maxName = this.getTextWidth(name, 9f, getHudFont(2)) + 26
                }

                this.drawPlayerHead(playerInfo.getLocationSkin(), 5.5f, offsetY.toFloat(), 12f, 12f, 2.5f)
                this.drawText(name, 20f, offsetY + 2.5f, 9f, getHudFont(1))

                if (prevIndex > maxSetting.getValueInt()) {
                    prevIndex++
                    index = prevIndex
                    break
                }

                prevIndex++
                offsetY += 15
            }
        }

        index = prevIndex

        this.setWidth(maxName.toInt())
        this.setHeight((index * 15) + 26)
    }
}
