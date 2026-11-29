package com.shindoclient.gui.modmenu.category.impl.game

import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.gui.modmenu.category.impl.GamesCategory
import com.shindoclient.management.mods.impl.InternalSettingsMod
import eu.shoroa.contrib.render.Blur
import com.shindoclient.management.color.palette.ColorPalette
import com.shindoclient.management.color.palette.ColorType
import java.awt.Color
import kotlin.math.max
import kotlin.math.min

open class GameScene(private val parent: GamesCategory, val name: String?, val description: String?, val icon: String?) {
    open fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    val x: Int
        get() = parent.getSceneX()

    val y: Int
        get() = parent.getSceneY()

    val width: Int
        get() = parent.getSceneWidth()

    val height: Int
        get() = parent.getSceneHeight()

    fun drawBackground(nvg: NanoVGManager, palette: ColorPalette) {
        if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
            Blur.drawBlur(Runnable { nvg.drawRect(this.x.toFloat(), this.y.toFloat(), this.width.toFloat(), this.height.toFloat(), palette.getBackgroundColor(ColorType.DARK)) })
            val colsidebar = palette.getBackgroundColor(ColorType.DARK)
            nvg.drawRect(this.x.toFloat(), this.y.toFloat(), this.width.toFloat(), this.height.toFloat(), Color(colsidebar.getRed(), colsidebar.getGreen(), colsidebar.getBlue(), 210))
        } else {
            nvg.drawRect(this.x.toFloat(), this.y.toFloat(), this.width.toFloat(), this.height.toFloat(), palette.getBackgroundColor(ColorType.DARK))
        }
    }

    companion object {
        fun anim(prevVal: Float, finalVal: Float, rate: Float, dt: Float): Float {
            if (prevVal == finalVal || rate == 0f) {
                return finalVal
            }
            val difference = finalVal - prevVal
            val nextValue = prevVal + (difference * (dt * rate))
            return if (finalVal > prevVal) min(nextValue, finalVal) else max(nextValue, finalVal)
        }
    }
}
