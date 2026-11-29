package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.awt.Color
import java.util.ArrayList
import java.util.Arrays
import java.util.Comparator

class ArrayListMod : HUDMod(Icons.TEXT_NUMBER_LIST_RTL_24, TranslateText.ARRAY_LIST, TranslateText.ARRAY_LIST_DESCRIPTION, "modlistdisplay", false) {
    private val backgroundSetting = BooleanSetting(TranslateText.BACKGROUND, this, true)

    private val hudSetting = BooleanSetting(TranslateText.HUD, this, false)
    private val renderSetting = BooleanSetting(TranslateText.RENDER, this, false)
    private val playerSetting = BooleanSetting(TranslateText.PLAYER, this, false)
    private val otherSetting = BooleanSetting(TranslateText.OTHER, this, false)

    private val modeSetting = ComboSetting(TranslateText.MODE, this, TranslateText.RIGHT, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.RIGHT), Option(TranslateText.LEFT))))


    @EventTarget fun onRender2D(event: EventNVG?) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val currentColor = instance.getColorManager().getCurrentColor()

        val enabledMods = ArrayList<Mod>()
        var maxWidth = 0

        for (m in instance.getModManager().getMods()) {
            if (!hudSetting.isToggled() && m.getCategory() == ModCategory.HUD) {
                continue
            }

            if (!renderSetting.isToggled() && m.getCategory() == ModCategory.RENDER) {
                continue
            }

            if (!playerSetting.isToggled() && m.getCategory() == ModCategory.PLAYER) {
                continue
            }

            if (!otherSetting.isToggled() && m.getCategory() == ModCategory.OTHER) {
                continue
            }

            if (m.isToggled() && !m.isHide()) {
                val nameWidth = this.getTextWidth(m.getName(), 8.5f, getHudFont(1))

                enabledMods.add(m)

                if (maxWidth < nameWidth) {
                    maxWidth = nameWidth.toInt()
                }
            }
        }

        enabledMods.sort(Comparator { m1: Mod?, m2: Mod? ->
            this.getTextWidth(m2!!.getName(), 8.5f, getHudFont(1)).toInt() - this.getTextWidth(m1!!.getName(), 8.5f, getHudFont(1)).toInt()
        })

        var y = 0
        var colorIndex = 0
        val isRight = modeSetting.getOption().getTranslate() == TranslateText.RIGHT

        for (m in enabledMods) {
            val nameWidth = this.getTextWidth(m.getName(), 8.5f, getHudFont(1))

            if (backgroundSetting.isToggled()) {
                this.drawRect((if (isRight) (maxWidth - nameWidth) else 0f), y.toFloat(), nameWidth + 5, 12f, Color(0, 0, 0, 100))
            }

            this.drawText(m.getName(), 3 + (if (isRight) (maxWidth - nameWidth) else 0f),
                y + 2.5f, 8.5f, getHudFont(1), currentColor.getInterpolateColor(colorIndex))

            y += 12
            colorIndex -= 10
        }

        this.setWidth(maxWidth + 4)
        this.setHeight(y)
    }
}
