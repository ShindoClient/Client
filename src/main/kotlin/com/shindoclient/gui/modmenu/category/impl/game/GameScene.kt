package com.shindoclient.gui.modmenu.category.impl.game

import com.shindoclient.gui.modmenu.category.impl.GamesCategory
import com.shindoclient.management.color.palette.ColorPalette
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.NanoVGManager
import eu.shoroa.contrib.render.Blur
import java.awt.Color
import kotlin.math.max
import kotlin.math.min


open class GameScene {
    private val parent: GamesCategory
    private val icon: String
    private val name: String
    private val description: String

    constructor(parent: GamesCategory, name: String, description: String, icon: String) {
        this.parent = parent
        this.name = name
        this.description = description
        this.icon = icon
    }

    open fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    fun getIcon(): String {
        return icon
    }

    fun getName(): String {
        return name
    }

    fun getDescription(): String {
        return description
    }

    fun getX(): Int {
        return parent.getSceneX()
    }

    fun getY(): Int {
        return parent.getSceneY()
    }

    fun getWidth(): Int {
        return parent.getSceneWidth()
    }

    fun getHeight(): Int {
        return parent.getSceneHeight()
    }

    fun anim(prevVal: Float, finalVal: Float, rate: Float, dt: Float): Float {
        if (prevVal == finalVal || rate == 0f) {
            return finalVal
        }
        val difference = finalVal - prevVal
        val nextValue = prevVal + (difference * (dt * rate))
        return if (finalVal > prevVal) min(nextValue, finalVal) else max(nextValue, finalVal)
    }

    fun drawBackground(nvg: NanoVGManager, palette: ColorPalette) {
        if (InternalSettingsMod.getInstance().getBlurSetting().isToggled()) {
            Blur.drawBlur(Runnable { nvg.drawRect(getX().toFloat(), getY().toFloat(), getWidth().toFloat(), getHeight().toFloat(), palette.getBackgroundColor(ColorType.DARK)) })
            val colsidebar = palette.getBackgroundColor(ColorType.DARK)
            nvg.drawRect(getX().toFloat(), getY().toFloat(), getWidth().toFloat(), getHeight().toFloat(), Color(colsidebar.red, colsidebar.green, colsidebar.blue, 210))
        } else {
            nvg.drawRect(getX().toFloat(), getY().toFloat(), getWidth().toFloat(), getHeight().toFloat(), palette.getBackgroundColor(ColorType.DARK))
        }
    }
}
