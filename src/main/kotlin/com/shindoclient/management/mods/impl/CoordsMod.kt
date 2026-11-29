package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import net.minecraft.util.BlockPos
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.util.ArrayList
import java.util.Arrays

class CoordsMod : SimpleHUDMod(Icons.POINT_SCAN_24, TranslateText.COORDS, TranslateText.COORDS_DEDSCRIPTION, "coordinates", false) {
    private val designSetting = ComboSetting(TranslateText.DESIGN, this, TranslateText.SIMPLE, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.SIMPLE), Option(TranslateText.FANCY))))
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)

    @EventTarget fun onRender2D(event: EventNVG?) {
        val design = designSetting.getOption()
        val nvg: NanoVGManager? = Shindo.Companion.getInstance().getNanoVGManager()

        if (design.getTranslate() == TranslateText.SIMPLE) {
            this.draw()
        } else {
            drawNanoVG()
        }
    }

    private fun drawNanoVG() {
        var biome: String? = ""
        val chunk = mc.theWorld.getChunkFromBlockCoords(BlockPos(mc.thePlayer))
        var maxWidth = 100
        biome = chunk.getBiome(BlockPos(mc.thePlayer), this.mc.theWorld.getWorldChunkManager()).biomeName

        if (maxWidth < (this.getTextWidth("Biome: " + biome, 9f, getHudFont(1)))) {
            maxWidth = (this.getTextWidth("Biome: " + biome, 9f, getHudFont(1)) + 12).toInt()
        } else {
            maxWidth = 107
        }

        this.drawBackground(maxWidth.toFloat(), 48f)
        this.drawText("X: " + mc.thePlayer.posX.toInt(), 5.5f, 5.5f, 9f, getHudFont(1))
        this.drawText("Y: " + mc.thePlayer.posY.toInt(), 5.5f, 15.5f, 9f, getHudFont(1))
        this.drawText("Z: " + mc.thePlayer.posZ.toInt(), 5.5f, 25.5f, 9f, getHudFont(1))
        this.drawText("Biome: " + biome, 5.5f, 35.5f, 9f, getHudFont(1))

        this.setWidth(maxWidth)
        this.setHeight(48)
    }

    override fun getText(): String {
        return "X: " + mc.thePlayer.posX.toInt() + " Y: " + mc.thePlayer.posY.toInt() + " Z: " + mc.thePlayer.posZ.toInt() + " "
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.MAP_PIN else null
    }
}
