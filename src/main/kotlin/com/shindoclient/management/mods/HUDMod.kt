package com.shindoclient.management.mods

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.mods.impl.InternalSettingsMod
import eu.shoroa.contrib.render.Blur
import com.shindoclient.gui.GuiEditHUD
import com.shindoclient.management.mods.settings.impl.combo.Option
import com.shindoclient.management.nanovg.font.Font
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.io.File

open class HUDMod(
    icon: String?,
    nameTranslate: TranslateText?,
    descriptionText: TranslateText?,
    alias: String?,
    restricted: Boolean
) : Mod(icon, nameTranslate, descriptionText, ModCategory.HUD, alias, restricted) {
    var x: Int = 100
    var y: Int = 100
    var draggingX: Int = 0
    var draggingY: Int = 0
    private var width = 100
    private var height = 100
    private var scale = 1.0f
    var isDragging: Boolean = false
    var isDraggable: Boolean = true


    fun save() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.save()
    }

    fun restore() {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.restore()
    }

    fun scissor(addX: Float, addY: Float, width: Float, height: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.scissor(x + (addX * scale), y + (addY * scale), width * scale, height * scale)
    }

    fun drawPlayerHead(location: ResourceLocation?, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawPlayerHead(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    fun drawRoundedImage(texture: Int, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(texture, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    @JvmOverloads fun drawRoundedImage(file: File?, addX: Float, addY: Float, width: Float, height: Float, radius: Float, alpha: Float = 1.0f) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(file, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, alpha)
    }

    fun drawRoundedImage(location: ResourceLocation?, addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRoundedImage(location, x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    @JvmOverloads fun drawArc(addX: Float, addY: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float, color: Color = this.fontColor) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawArc(x + (addX * scale), y + (addY * scale), radius * scale, startAngle, endAngle, strokeWidth * scale, color)
    }

    fun drawShadow(addX: Float, addY: Float, width: Float, height: Float, radius: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawShadow(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale)
    }

    @JvmOverloads fun drawRect(addX: Float, addY: Float, width: Float, height: Float, color: Color = this.fontColor) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.drawRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, color)
    }

    @JvmOverloads fun drawRoundedRect(addX: Float, addY: Float, width: Float, height: Float, radius: Float, color: Color = this.fontColor) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        if (width < 0) {
            return
        }

        if (height < 0) {
            return
        }

        nvg.drawRoundedRect(x + (addX * scale), y + (addY * scale), width * scale, height * scale, radius * scale, color)
    }

    @JvmOverloads fun drawBackground(addX: Float, addY: Float, width: Float, height: Float, radius: Float = 6 * scale) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val colorManager = instance.getColorManager()
        val currentColor = colorManager.getCurrentColor()
        val setting: ComboSetting = InternalSettingsMod.Companion.getInstance().getModThemeSetting()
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
        val isBlur: Boolean = InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()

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
            nvg.drawGradientRoundedRect(x, y, lastWidth, lastHeight, radius, ColorUtils.applyAlpha(currentColor.getColor1(), 220), ColorUtils.applyAlpha(currentColor.getColor2(), 220))
        } else if (isLight) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(240, 240, 240, 220))
        } else if (isDark) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(20, 20, 20, 220))
        }
        if (isRect || isSimpGrad) {
            nvg.drawRect(x, y, lastWidth, lastHeight, Color(20, 20, 20, 165))
        }
        if (isSimpGrad) {
            nvg.drawHorizontalGradientRect(x, y - (2 * scale), lastWidth, (2 * scale), ColorUtils.interpolateColors(8, 0, currentColor.getColor1(), currentColor.getColor2()), ColorUtils.interpolateColors(10, 20, currentColor.getColor1(), currentColor.getColor2()))
        }
        if (isModern) {
            nvg.drawRoundedRect(x, y, lastWidth, lastHeight, radius, Color(0, 0, 0, 110))
            nvg.drawOutlineRoundedRect(x, y, lastWidth, lastHeight, radius, .5f, Color(255, 255, 255, 80))
        }
    }

    fun drawBackground(width: Float, height: Float) {
        drawBackground(0f, 0f, width, height, 6 * scale)
    }

    fun drawBackground(width: Float, height: Float, radius: Float) {
        drawBackground(0f, 0f, width, height, radius)
    }

    @JvmOverloads fun drawText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color = this.fontColor) {
        var addX = addX
        var addY = addY
        if (font === Fonts.MOJANGLES) {
            addX = addX - 0.5f
            addY = addY - 1.3f
        }

        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        val lastSize = size * scale
        val theme: Option = InternalSettingsMod.Companion.getInstance().getModThemeSetting().getOption()
        val isText = theme.getTranslate() == TranslateText.TEXT

        if (isText) {
            nvg.save()
            nvg.fontBlur(20f)
            nvg.drawText(text, x + (addX * scale), y + (addY * scale), Color(0, 0, 0, 150), lastSize, font)
            nvg.restore()
        }

        nvg.drawText(text, x + (addX * scale), y + (addY * scale), Color(color.getRed(), color.getGreen(), color.getBlue(), 180), lastSize, font)
    }

    fun scale(addX: Float, addY: Float, width: Float, height: Float, nvgScale: Float) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        nvg.scale(x + (addX * scale), y + (addY * scale), width * scale, height * scale, nvgScale)
    }

    @JvmOverloads fun drawCenteredText(text: String?, addX: Float, addY: Float, size: Float, font: Font?, color: Color = this.fontColor) {
        var addY = addY
        if (font === Fonts.MOJANGLES) {
            addY = addY - 1f
        }

        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        val lastSize = size * scale

        nvg.drawCenteredText(text, x + (addX * scale), y + (addY * scale), color, lastSize, font)
    }

    fun getTextWidth(text: String?, size: Float, font: Font): Float {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        return nvg.getTextWidth(text, size, font)
    }

    fun getFontColor(alpha: Int): Color {
        val setting: ComboSetting = InternalSettingsMod.Companion.getInstance().getModThemeSetting()
        val theme = setting.getOption()

        val isDark = theme.getTranslate() == TranslateText.DARK
        val isLight = theme.getTranslate() == TranslateText.LIGHT

        if (isDark || isLight) {
            return Shindo.Companion.getInstance().getColorManager().getCurrentColor().getInterpolateColor(alpha)
        }

        return Color(255, 255, 255, alpha)
    }

    val fontColor: Color
        get() = getFontColor(255)

    val isEditing: Boolean
        get() = mc.currentScreen is GuiEditHUD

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

    fun getScale(): Float {
        return scale
    }

    fun setScale(scale: Float) {
        if (scale > 5.0 || scale < 0.2) {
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

    fun getHudFont(`in`: Int): Font {
        if (InternalSettingsMod.Companion.getInstance().getMCHUDFont().isToggled()) return Fonts.MOJANGLES
        when (`in`) {
            1 -> return Fonts.REGULAR
            2 -> return Fonts.MEDIUM
            3 -> return Fonts.SEMIBOLD
            else -> return Fonts.REGULAR
        }
    }
}
