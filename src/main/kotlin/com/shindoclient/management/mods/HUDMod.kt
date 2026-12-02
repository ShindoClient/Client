package com.shindoclient.management.mods

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.ColorUtils.applyAlpha
import com.shindoclient.utils.ColorUtils.interpolateColors
import eu.shoroa.contrib.render.Blur
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.io.File


open class HUDMod : Mod {
    private var x: Int
    private var y: Int
    private var width: Int
    private var height: Int
    private var scale: Float

    private var draggingX: Int? = null
    private var draggingY: Int? = null

    private var dragging: Boolean? = null
    private var draggable: Boolean


    constructor(icon: String, nameTranslate: TranslateText, descriptionText: TranslateText, alias: String, restricted: Boolean) :
            super(icon, nameTranslate, descriptionText, ModCategory.HUD, alias, restricted) {

        this.x = 100
        this.y = 100
        this.width = 100
        this.height = 100
        this.scale = 1.0f
        this.draggable = true
    }

    fun save() {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.save()
    }

    fun restore() {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.restore()
    }

    fun scissor(addX: Float, addY: Float, width: Float, height: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.scissor(x + (addX * scale), y + (addY * scale), width * scale, height * scale)
    }

    fun drawPlayerHead(location: ResourceLocation?, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawPlayerHead(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    fun drawRoundedImage(texture: Int, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(texture, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    fun drawRoundedImage(file: File, addX: Float, addY: Float, width: Float, height: Float, radius: Float, alpha: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(file, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, alpha)
    }

    fun drawRoundedImage(file: File, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        drawRoundedImage(file, addX, addY, width, height, radius, 1.0f)
    }

    fun drawRoundedImage(location: ResourceLocation, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    fun drawArc(addX: Float, addY: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float, color: Color) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawArc(x + (addX * scale), y + (addY * scale), radius * scale, startAngle, endAngle, strokeWidth * scale, color)
    }

    fun drawArc(addX: Float, addY: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float) {
        drawArc(addX, addY, radius, startAngle, endAngle, strokeWidth, this.getFontColor())
    }

    fun drawShadow(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawShadow(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    fun drawRect(addX: Float, addY: Float, width: Float, height: Float, color: Color) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, color)
    }

    fun drawRect(addX: Float, addY: Float, width: Float, height: Float) {
        drawRect(addX, addY, width, height, this.getFontColor())
    }

    fun drawRoundedRect(addX: Float, addY: Float, width: Float, height: Float, radius: Float, color: Color) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()

        if (width < 0) {
            return
        }

        if (height < 0) {
            return
        }

        nvg.drawRoundedRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, color)
    }

    fun drawRoundedRect(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        drawRoundedRect(addX, addY, width, height, radius, this.getFontColor())
    }

    fun drawBackground(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance = getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val currentColor = colorManager.getCurrentColor()
        val setting = InternalSettingsMod.getInstance().getModThemeSetting()
        val theme = setting.getOption()

        val isNormal = theme.getTranslate() == TranslateText.NORMAL
        val isVanilla = theme.getTranslate() == TranslateText.VANILLA
        val isGlow = theme.getTranslate() == TranslateText.GLOW
        val isVanillaGlow = theme.getTranslate() == TranslateText.VANILLA_GLOW
        val isOutline = theme.getTranslate() == TranslateText.OUTLINE
        val isOutlineGlow = theme.getTranslate() == TranslateText.OUTLINE_GLOW
        val isShadow = theme.getTranslate() == TranslateText.SHADOW
        val isDark = theme.getTranslate() == TranslateText.DARK
        val isLight = theme.getTranslate() == TranslateText.LIGHT
        val isRect = theme.getTranslate() == TranslateText.RECT
        val isModern = theme.getTranslate() == TranslateText.MODERN
        val isSimpGrad = theme.getTranslate() == TranslateText.GRADIENT_SIMPLE
        val isBlur = InternalSettingsMod.getInstance().getBlurSetting().isToggled()

        val lastWidth = width * scale
        val lastHeight = height * scale
        val x = this.x + (addX * scale)
        val y = this.y + (addY * scale)

        if (isBlur && mc.currentScreen !is GuiEditHUD) Blur.drawBlurMod(x, y, lastWidth, lastHeight, radius)

        if (isNormal || isVanilla || isShadow || isDark || isLight || isModern) {
            nvg.drawShadow(x, y, lastWidth, lastHeight, radius - 0.75f)
        } else if (isGlow || isVanillaGlow) {
            nvg.drawGradientShadow(x, y, lastWidth, lastHeight, radius, currentColor.getColor1(), currentColor.getColor2())
        } else if (isOutline || isOutlineGlow) {
            if (isOutline) {
                nvg.drawShadow(x - 2, y - 2, lastWidth + 4, lastHeight + 4, radius + 2)
            } else {
                nvg.drawGradientShadow(x - 2, y - 2, lastWidth + 4, lastHeight + 4, radius + 2, currentColor.getColor1(), currentColor.getColor2())
            }
        }

        if (isOutline || isOutlineGlow) {
            nvg.drawGradientOutlineRoundedRect(x - 1, y - 1, lastWidth + 2, lastHeight + 2, radius + 1, 1.5f, currentColor.getColor1(), currentColor.getColor2())
        }

        if (isVanilla || isVanillaGlow || isOutline || isOutlineGlow) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(0, 0, 0, 100))
        } else if (isNormal || isGlow) {
            nvg.drawGradientRoundedRect(x, y, lastWidth, lastHeight, radius, applyAlpha(currentColor.getColor1(), 220), applyAlpha(currentColor.getColor2(), 220))
        } else if (isLight) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(240, 240, 240, 220))
        } else if (isDark) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(20, 20, 20, 220))
        }
        if (isRect || isSimpGrad) {
            nvg.drawRect(x, y, lastWidth, lastHeight, Color(20, 20, 20, 165))
        }
        if (isSimpGrad) {
            nvg.drawHorizontalGradientRect(x, y - (2 * scale), lastWidth, (2 * scale), interpolateColors(8, 0, currentColor.getColor1(), currentColor.getColor2()), interpolateColors(10, 20, currentColor.getColor1(), currentColor.getColor2()))
        }
        if (isModern) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(0, 0, 0, 110))
            nvg.drawOutlineRoundedRect(x, y, lastWidth, lastHeight, radius, .5f, Color(255, 255, 255, 80))
        }
    }

    fun drawBackground(width: Float, height: Float) {
        drawBackground(0f, 0f, width, height, 6 * scale)
    }

    fun drawBackground(addX: Float, addY: Float, width: Float, height: Float) {
        drawBackground(addX, addY, width, height, 6 * scale)
    }

    fun drawBackground(width: Float, height: Float, radius: Float) {
        drawBackground(0f, 0f, width, height, radius)
    }

    fun drawText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color) {
        var addX = addX
        var addY = addY
        if (font === Fonts.MOJANGLES) {
            addX -= 0.5f
            addY -= 1.3f
        }

        val nvg = getInstance().getNanoVGManager()
        val lastSize = size * scale
        val theme = InternalSettingsMod.getInstance().getModThemeSetting().getOption()
        val isText = theme.getTranslate() == TranslateText.TEXT

        if (isText) {
            nvg.save()
            nvg.fontBlur(20f)
            nvg.drawText(text!!, x + (addX * scale), y + (addY * scale), Color(0, 0, 0, 150), lastSize, font!!)
            nvg.restore()
        }

        nvg.drawText(text!!, x + (addX * scale), y + (addY * scale), Color(color.red, color.green, color.blue, 180), lastSize, font!!)
    }

    fun scale(addX: Float, addY: Float, width: Float, height: Float, nvgScale: Float) {
        val nvg = getInstance().getNanoVGManager()

        nvg.scale(x + (addX * scale), y + (addY * scale), width * scale, height * scale, nvgScale)
    }

    fun drawText(text: String?, addX: Float, addY: Float, size: Float, font: Font?) {
        drawText(text, addX, addY, size, font, getFontColor())
    }

    fun drawCenteredText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color?) {
        var addY = addY
        if (font === Fonts.MOJANGLES) {
            addY -= 1f
        }

        val nvg = getInstance().getNanoVGManager()
        val lastSize = size * scale

        nvg.drawCenteredText(text!!, x + (addX * scale), y + (addY * scale), color!!, lastSize, font!!)
    }

    fun drawCenteredText(text: String?, addX: Float, addY: Float, size: Float, font: Font?) {
        drawCenteredText(text, addX, addY, size, font, getFontColor())
    }

    fun getTextWidth(text: String, size: Float, font: Font): Float {
        val nvg = getInstance().getNanoVGManager()

        return nvg.getTextWidth(text, size, font)
    }

    fun getFontColor(alpha: Int): Color {
        val setting = InternalSettingsMod.getInstance().getModThemeSetting()
        val theme = setting.getOption()

        val isDark = theme.getTranslate() == TranslateText.DARK
        val isLight = theme.getTranslate() == TranslateText.LIGHT

        if (isDark || isLight) {
            return getInstance().getColorManager().getCurrentColor().getInterpolateColor(alpha)
        }

        return Color(255, 255, 255, alpha)
    }

    fun getFontColor(): Color {
        return getFontColor(255)
    }

    fun isEditing(): Boolean {
        return mc.currentScreen is GuiEditHUD
    }

    fun getX(): Int {
        return x
    }

    fun setX(x: Int) {
        this.x = x
    }

    fun getY(): Int {
        return y
    }

    fun setY(y: Int) {
        this.y = y
    }

    fun getDraggingX(): Int? {
        return draggingX
    }

    fun setDraggingX(draggingX: Int) {
        this.draggingX = draggingX
    }

    fun getDraggingY(): Int? {
        return draggingY
    }

    fun setDraggingY(draggingY: Int) {
        this.draggingY = draggingY
    }

    fun getWidth(): Int {
        return (width * scale).toInt()
    }

    fun setWidth(width: Int) {
        this.width = width
    }

    fun getHeight(): Int {
        return (height * scale).toInt()
    }

    fun setHeight(height: Int) {
        this.height = height
    }

    fun isDragging(): Boolean? {
        return dragging
    }

    fun setDragging(dragging: Boolean) {
        this.dragging = dragging
    }

    fun getScale(): Float {
        return scale
    }

    fun setScale(scale: Float) {
        if (scale !in 0.2..5.0) {
            if (scale > 5.0) {
                this.scale = 5.0f
            }

            if (scale < 0.2) {
                this.scale = 0.2f
            }

            return
        }

        this.scale = scale
    }

    fun isDraggable(): Boolean {
        return draggable
    }

    fun setDraggable(draggable: Boolean) {
        this.draggable = draggable
    }

    fun getHudFont(`in`: Int): Font {
        if (InternalSettingsMod.getInstance().getMCHUDFont().isToggled()) return Fonts.MOJANGLES
        return when (`in`) {
            1 -> Fonts.REGULAR
            2 -> Fonts.MEDIUM
            3 -> Fonts.SEMIBOLD
            else -> Fonts.REGULAR
        }
    }
}
