@file:Suppress("UNUSED")

package com.shindoclient.ext

import com.shindoclient.animation.ColorAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.types.Rect
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.util.ResourceLocation

import java.io.File
import java.awt.Color

fun MouseUtils.isInside(mouseX: Number, mouseY: Number, x: Number, y: Number, width: Number, height: Number): Boolean =
    isInside(mouseX.toInt(), mouseY.toInt(), x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble())

fun MouseUtils.isInside(mouseX: Any, mouseY: Any, x: Any, y: Any, width: Any, height: Any): Boolean =
    isInside(mouseX as Int, mouseY as Int, x as Double, y as Double, width as Double, height as Double)


// NVG

fun NanoVGManager.drawRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color: Color,
) = this.drawRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color)

fun NanoVGManager.drawRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color: Number,
) = this.drawRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color.toInt())

fun NanoVGManager.drawRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color: Color,
) = this.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat(), color)

fun NanoVGManager.drawRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color: Number,
) = this.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat(), color.toInt())

fun NanoVGManager.drawRoundedRect(
    rect: Rect,
    radius: Number,
    color: Number,
) = this.drawRoundedRect(rect, radius.toFloat(), color.toInt())

fun NanoVGManager.drawRoundedRect(
    rect: Rect,
    radius: Number,
    color: Color,
) = this.drawRoundedRect(rect, radius.toFloat(), color)

fun NanoVGManager.drawRoundedRectVarying(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    topLeftRadius: Number,
    topRightRadius: Number,
    bottomLeftRadius: Number,
    bottomRightRadius: Number,
    color: Color,
) = this.drawRoundedRectVarying(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    topLeftRadius.toFloat(),
    topRightRadius.toFloat(),
    bottomLeftRadius.toFloat(),
    bottomRightRadius.toFloat(),
    color,
)

fun NanoVGManager.drawRoundedRectVarying(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    topLeftRadius: Number,
    topRightRadius: Number,
    bottomLeftRadius: Number,
    bottomRightRadius: Number,
    color: Number,
) = this.drawRoundedRectVarying(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    topLeftRadius.toFloat(),
    topRightRadius.toFloat(),
    bottomLeftRadius.toFloat(),
    bottomRightRadius.toFloat(),
    color.toInt(),
)

fun NanoVGManager.drawVerticalGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Color,
    color2: Color,
) = this.drawVerticalGradientRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color1, color2)

fun NanoVGManager.drawVerticalGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Number,
    color2: Number,
) = this.drawVerticalGradientRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    color1.toInt(),
    color2.toInt(),
)

fun NanoVGManager.drawHorizontalGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Color,
    color2: Color,
) = this.drawHorizontalGradientRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color1, color2)

fun NanoVGManager.drawHorizontalGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Number,
    color2: Number,
) = this.drawHorizontalGradientRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    color1.toInt(),
    color2.toInt(),
)

fun NanoVGManager.drawGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Color,
    color2: Color,
) = this.drawGradientRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color1, color2)

fun NanoVGManager.drawGradientRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color1: Number,
    color2: Number,
) = this.drawGradientRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color1.toInt(), color2.toInt())

fun NanoVGManager.drawGradientRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Color,
    color2: Color,
) = this.drawGradientRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1,
    color2,
)

fun NanoVGManager.drawGradientRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Number,
    color2: Number,
) = this.drawGradientRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1.toInt(),
    color2.toInt(),
)

fun NanoVGManager.drawOutlineRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    strokeWidth: Number,
    color: Color,
) = this.drawOutlineRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    strokeWidth.toFloat(),
    color,
)

fun NanoVGManager.drawOutlineRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    strokeWidth: Number,
    color: Number,
) = this.drawOutlineRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    strokeWidth.toFloat(),
    color.toInt(),
)

fun NanoVGManager.drawGradientOutlineRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    strokeWidth: Number,
    color1: Color,
    color2: Color,
) = this.drawGradientOutlineRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    strokeWidth.toFloat(),
    color1,
    color2,
)

fun NanoVGManager.drawGradientOutlineRoundedRect(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    strokeWidth: Number,
    color1: Number,
    color2: Number,
) = this.drawGradientOutlineRoundedRect(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    strokeWidth.toFloat(),
    color1.toInt(),
    color2.toInt(),
)

fun NanoVGManager.drawArrow(
    x: Number,
    y: Number,
    size: Number,
    angle: Number,
    color: Color,
) = this.drawArrow(x.toFloat(), y.toFloat(), size.toFloat(), angle.toFloat(), color)

fun NanoVGManager.drawArrow(
    x: Number,
    y: Number,
    size: Number,
    angle: Number,
    color: Number,
) = this.drawArrow(x.toFloat(), y.toFloat(), size.toFloat(), angle.toFloat(), color.toInt())

fun NanoVGManager.drawShadow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    strength: Number,
) = this.drawShadow(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat(), strength.toInt())

fun NanoVGManager.drawShadow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
) = this.drawShadow(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat())

fun NanoVGManager.drawGradientShadow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Color,
    color2: Color,
) = this.drawGradientShadow(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1,
    color2,
)

fun NanoVGManager.drawGradientShadow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Number,
    color2: Number,
) = this.drawGradientShadow(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1.toInt(),
    color2.toInt(),
)

fun NanoVGManager.drawRoundedGlow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Color,
    strength: Number,
) = this.drawRoundedGlow(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1,
    strength.toInt(),
)

fun NanoVGManager.drawRoundedGlow(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    color1: Number,
    strength: Number,
) = this.drawRoundedGlow(
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    color1.toInt(),
    strength.toInt(),
)

fun NanoVGManager.drawCircle(
    x: Number,
    y: Number,
    radius: Number,
    color: Color,
) = this.drawCircle(x.toFloat(), y.toFloat(), radius.toFloat(), color)

fun NanoVGManager.drawCircle(
    x: Number,
    y: Number,
    radius: Number,
    color: Number,
) = this.drawCircle(x.toFloat(), y.toFloat(), radius.toFloat(), color.toInt())

fun NanoVGManager.drawArc(
    x: Number,
    y: Number,
    radius: Number,
    startAngle: Number,
    endAngle: Number,
    strokeWidth: Number,
    color: Color,
) = this.drawArc(
    x.toFloat(),
    y.toFloat(),
    radius.toFloat(),
    startAngle.toFloat(),
    endAngle.toFloat(),
    strokeWidth.toFloat(),
    color,
)

fun NanoVGManager.drawArc(
    x: Number,
    y: Number,
    radius: Number,
    startAngle: Number,
    endAngle: Number,
    strokeWidth: Number,
    color: Number,
) = this.drawArc(
    x.toFloat(),
    y.toFloat(),
    radius.toFloat(),
    startAngle.toFloat(),
    endAngle.toFloat(),
    strokeWidth.toFloat(),
    color.toInt(),
)

fun NanoVGManager.drawGradientCircle(
    x: Number,
    y: Number,
    radius: Number,
    color1: Color,
    color2: Color,
) = this.drawGradientCircle(x.toFloat(), y.toFloat(), radius.toFloat(), color1, color2)

fun NanoVGManager.drawGradientCircle(
    x: Number,
    y: Number,
    radius: Number,
    color1: Number,
    color2: Number,
) = this.drawGradientCircle(x.toFloat(), y.toFloat(), radius.toFloat(), color1.toInt(), color2.toInt())

fun NanoVGManager.fontBlur(blur: Number) = this.fontBlur(blur.toFloat())

fun NanoVGManager.drawText(
    text: String,
    x: Number,
    y: Number,
    color: Color,
    size: Number,
    font: Font,
) = this.drawText(text, x.toFloat(), y.toFloat(), color, size.toFloat(), font)

fun NanoVGManager.drawText(
    text: String,
    x: Number,
    y: Number,
    color: Number,
    size: Number,
    font: Font,
) = this.drawText(text, x.toFloat(), y.toFloat(), color.toInt(), size.toFloat(), font)

fun NanoVGManager.drawBlurredText(
    text: String,
    x: Number,
    y: Number,
    color: Color,
    blurRadius: Number,
    size: Number,
    align: Number,
    font: Font,
) = this.drawBlurredText(
    text,
    x.toFloat(),
    y.toFloat(),
    color,
    blurRadius.toFloat(),
    size.toFloat(),
    align.toInt(),
    font,
)

fun NanoVGManager.drawBlurredText(
    text: String,
    x: Number,
    y: Number,
    color: Number,
    blurRadius: Number,
    size: Number,
    align: Number,
    font: Font,
) = this.drawBlurredText(
    text,
    x.toFloat(),
    y.toFloat(),
    color.toInt(),
    blurRadius.toFloat(),
    size.toFloat(),
    align.toInt(),
    font,
)

fun NanoVGManager.drawTextGlowing(
    text: String,
    x: Number,
    y: Number,
    color: Color,
    blurRadius: Number,
    size: Number,
    font: Font,
) = this.drawTextGlowing(text, x.toFloat(), y.toFloat(), color, blurRadius.toFloat(), size.toFloat(), font)

fun NanoVGManager.drawTextGlowing(
    text: String,
    x: Number,
    y: Number,
    color: Number,
    blurRadius: Number,
    size: Number,
    font: Font,
) = this.drawTextGlowing(text, x.toFloat(), y.toFloat(), color.toInt(), blurRadius.toFloat(), size.toFloat(), font)

fun NanoVGManager.drawCenteredTextGlowing(
    text: String,
    x: Number,
    y: Number,
    color: Color,
    blurRadius: Number,
    size: Number,
    font: Font,
) = this.drawCenteredTextGlowing(text, x.toFloat(), y.toFloat(), color, blurRadius.toFloat(), size.toFloat(), font)

fun NanoVGManager.drawCenteredTextGlowing(
    text: String,
    x: Number,
    y: Number,
    color: Number,
    blurRadius: Number,
    size: Number,
    font: Font,
) = this.drawCenteredTextGlowing(
    text,
    x.toFloat(),
    y.toFloat(),
    color.toInt(),
    blurRadius.toFloat(),
    size.toFloat(),
    font,
)

fun NanoVGManager.drawTextBox(
    text: String,
    x: Number,
    y: Number,
    maxWidth: Number,
    color: Color,
    size: Number,
    font: Font,
) = this.drawTextBox(text, x.toFloat(), y.toFloat(), maxWidth.toFloat(), color, size.toFloat(), font)

fun NanoVGManager.drawTextBox(
    text: String,
    x: Number,
    y: Number,
    maxWidth: Number,
    color: Number,
    size: Number,
    font: Font,
) = this.drawTextBox(text, x.toFloat(), y.toFloat(), maxWidth.toFloat(), color.toInt(), size.toFloat(), font)

fun NanoVGManager.drawCenteredText(
    text: String,
    x: Number,
    y: Number,
    color: Color,
    size: Number,
    font: Font,
) = this.drawCenteredText(text, x.toFloat(), y.toFloat(), color, size.toFloat(), font)

fun NanoVGManager.drawCenteredText(
    text: String,
    x: Number,
    y: Number,
    color: Number,
    size: Number,
    font: Font,
) = this.drawCenteredText(text, x.toFloat(), y.toFloat(), color.toInt(), size.toFloat(), font)

fun NanoVGManager.getTextWidth(
    text: String,
    size: Number,
    font: Font,
) = this.getTextWidth(text, size.toFloat(), font)

fun NanoVGManager.getTextHeight(
    text: String,
    size: Number,
    font: Font,
) = this.getTextHeight(text, size.toFloat(), font)

fun NanoVGManager.getTextBoxHeight(
    text: String,
    size: Number,
    font: Font,
    maxWidth: Number,
) = this.getTextBoxHeight(text, size.toFloat(), font, maxWidth.toFloat())


fun NanoVGManager.scale(
    x: Number,
    y: Number,
    scale: Number,
) = this.scale(x.toFloat(), y.toFloat(), scale.toFloat())

fun NanoVGManager.scale(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    scale: Number,
) = this.scale(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), scale.toFloat())

fun NanoVGManager.rotate(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    angle: Number,
) = this.rotate(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), angle.toFloat())

fun NanoVGManager.translate(
    x: Number,
    y: Number,
) = this.translate(x.toFloat(), y.toFloat())

fun NanoVGManager.setAlpha(alpha: Number) = this.setAlpha(alpha.toFloat())

fun NanoVGManager.scissor(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
) = this.scissor(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())

fun NanoVGManager.intersectScissor(
    x: Number,
    y: Number,
    width: Number,
    height: Number,
) = this.intersectScissor(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())

fun NanoVGManager.drawSvg(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color: Color,
) = this.drawSvg(location, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color)

fun NanoVGManager.drawSvg(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    color: Number,
) = this.drawSvg(location, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), color.toInt())

fun NanoVGManager.drawImage(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
) = this.drawImage(location, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())

fun NanoVGManager.drawImage(
    file: File,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
) = this.drawImage(file, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())

fun NanoVGManager.drawImage(
    texture: Number,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    alpha: Number,
    flags: Number,
) = this.drawImage(
    texture.toInt(),
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    alpha.toFloat(),
    flags.toInt(),
)

fun NanoVGManager.drawImage(
    texture: Number,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    alpha: Number,
) = this.drawImage(texture.toInt(), x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), alpha.toFloat())

fun NanoVGManager.drawImage(
    texture: Number,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
) = this.drawImage(texture.toInt(), x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat())

fun NanoVGManager.drawRoundedImage(
    texture: Number,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    alpha: Number,
) = this.drawRoundedImage(
    texture.toInt(),
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    alpha.toFloat(),
)

fun NanoVGManager.drawRoundedImage(
    texture: Number,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
) = this.drawRoundedImage(
    texture.toInt(),
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
)

fun NanoVGManager.drawPlayerHead(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    alpha: Number,
) = this.drawPlayerHead(
    location,
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    alpha.toFloat(),
)

fun NanoVGManager.drawPlayerHead(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
) = this.drawPlayerHead(location, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat())

fun NanoVGManager.drawRoundedImage(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    alpha: Number,
) = this.drawRoundedImage(
    location,
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    alpha.toFloat(),
)

fun NanoVGManager.drawRoundedImage(
    location: ResourceLocation,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
) = this.drawRoundedImage(location, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat())

fun NanoVGManager.drawRoundedImage(
    file: File,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
    alpha: Number,
) = this.drawRoundedImage(
    file,
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    radius.toFloat(),
    alpha.toFloat(),
)

fun NanoVGManager.drawRoundedImage(
    file: File,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    radius: Number,
) = this.drawRoundedImage(file, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), radius.toFloat())


// ANIMATION

fun SimpleAnimation.setValue(value: Number) = setValue(value.toFloat())

fun SimpleAnimation.getValueI(): Int = value.toInt()

fun SimpleAnimation.setAnimation(
    value: Number,
    speed: Number,
) = setAnimation(value.toFloat(), speed.toDouble())

fun ScreenAnimation.wrap(
    glRender: Runnable?,
    task: Runnable,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    animationProgress: Float,
    alphaProgress: Float,
) = wrap(glRender, task, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), animationProgress, alphaProgress)

fun ScreenAnimation.wrap(
    task: Runnable,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    animationProgress: Float,
    alphaProgress: Float,
    stencil: Boolean,
) = wrap(
    null,
    task,
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    animationProgress,
    alphaProgress,
    stencil,
)

fun ScreenAnimation.wrap(
    task: Runnable,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    animationProgress: Float,
    alphaProgress: Float,
) = wrap(
    null,
    task,
    x.toFloat(),
    y.toFloat(),
    width.toFloat(),
    height.toFloat(),
    animationProgress,
    alphaProgress,
    false,
)

fun ScreenAnimation.wrap(
    task: Runnable,
    x: Number,
    y: Number,
    width: Number,
    height: Number,
    progress: Float,
) = wrap(null, task, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), progress, progress, false)

fun ColorAnimation.reset(color: Color = Color(0, 0, 0, 0)) = setColor(color)
