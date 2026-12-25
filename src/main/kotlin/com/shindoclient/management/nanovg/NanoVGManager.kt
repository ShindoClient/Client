package com.shindoclient.management.nanovg

import com.shindoclient.injection.interfaces.IFontRenderer
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.nanovg.asset.AssetManager
import com.shindoclient.management.nanovg.font.Font
import com.shindoclient.management.nanovg.font.FontManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.types.CircQueue
import com.shindoclient.types.Rect
import com.shindoclient.types.Size
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.IOUtils
import com.shindoclient.utils.MathUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.ResourceLocation
import org.lwjgl.nanovg.NVGColor
import org.lwjgl.nanovg.NVGPaint
import org.lwjgl.nanovg.NanoVG
import org.lwjgl.nanovg.NanoVGGL2
import org.lwjgl.opengl.GL11
import org.lwjgl.system.MemoryUtil
import java.awt.Color
import java.io.File
import java.nio.ByteBuffer
import java.nio.FloatBuffer
import java.nio.IntBuffer
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/*
* Copyright (C) 2021-2024 Polyfrost Inc. and contributors.
* <https://polyfrost.org> <https://github.com/Polyfrost>
*
*  OneConfig is licensed under the terms of version 3 of the GNU Lesser
* General Public License as published by the Free Software Foundation, AND
* under the Additional Terms Applicable to OneConfig, as published by Polyfrost Inc.,
* either version 1.1 of the Additional Terms, or (at your option) any later
* version.
*
* A copy of version 3 of the GNU Lesser General Public License is
* found below, along with the Additional Terms Applicable to OneConfig.
* A copy of version 3 of the GNU General Public License, which supplements
* version 3 of the GNU Lesser General Public License, is also found below.
*
* https://github.com/Polyfrost/OneConfig/blob/develop-v0/LICENSE
*/

class NanoVGManager {
	private val mc: Minecraft = Minecraft.getMinecraft()
	private val glyphs = ResourceLocation("font/glyph_sizes.bin")
	private var glyphSizes: ByteBuffer
	private val glyphWidth = ByteArray(65536)

	private val f4Buff: FloatBuffer = MemoryUtil.memAllocFloat(4)
	private val i1buff1: IntBuffer = MemoryUtil.memAllocInt(1)
	private val i1buff2: IntBuffer = MemoryUtil.memAllocInt(1)

	private val colorQueue = CircQueue(NVGColor.calloc(), NVGColor.calloc(), NVGColor.calloc(), NVGColor.calloc())
	private val paintQueue = CircQueue(NVGPaint.calloc(), NVGPaint.calloc(), NVGPaint.calloc(), NVGPaint.calloc())

	private var nvg: Long = 0

	private var fontManager: FontManager
	private var assetManager: AssetManager

	init {
		nvg = NanoVGGL2.nvgCreate(NanoVGGL2.NVG_ANTIALIAS or NanoVGGL2.NVG_STENCIL_STROKES)

		if (nvg == 0L) {
			ShindoLogger.error("Failed to create NanoVG context")
			mc.shutdown()
		}

		fontManager = FontManager()
		fontManager.init(nvg)

		assetManager = AssetManager()

		glyphSizes = IOUtils.resourceToByteBuffer(glyphs)!!
		for (i in glyphWidth.indices) {
			glyphWidth[i] = glyphSizes.get()
		}
	}

	fun destroy() {
		NanoVGGL2.nvgDelete(this.nvg)

		for (i in 0..3) {
			colorQueue.poll()
				.free()
			paintQueue.poll()
				.free()
		}

		MemoryUtil.memFree(f4Buff)
		MemoryUtil.memFree(i1buff1)
		MemoryUtil.memFree(i1buff2)
	}

	fun getColor(color: Color): NVGColor {
		return getColor(color.rgb)
	}

	fun getColor(r: Float, g: Float, b: Float, a: Float): NVGColor {
		val nvgColor = colorQueue.poll()
		nvgColor.r(r)
		nvgColor.g(g)
		nvgColor.b(b)
		nvgColor.a(a)

		return nvgColor
	}

	fun getColor(color: Int): NVGColor = getColor(
		(color shr 16 and 0xFF) / 255f,
		(color shr 8 and 0xFF) / 255f,
		(color and 0xFF) / 255f,
		(color shr 24 and 0xFF) / 255f,
	)

	fun getAvailablePaint(): NVGPaint = paintQueue.poll()

	fun imageSize(imageId: Int, src: Size) {
		NanoVG.nvgImageSize(nvg, imageId, i1buff1, i1buff2)
		src[i1buff1.get(0)
			.toFloat()] = i1buff2.get(0)
			.toFloat()
	}


	fun getImageSize(location: ResourceLocation?, out: Size) {
		if (location != null && assetManager.loadImage(nvg, location)) {
			val image = assetManager.getImage(location)
			if (image > 0) {
				imageSize(image, out)
				return
			}
		}
		out[0f] = 0f
	}

	@JvmOverloads
	fun setupAndDraw(task: Runnable, scale: Boolean = true) {
		val sr = ScaledResolution(mc)

		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS)
		NanoVG.nvgBeginFrame(nvg, mc.displayWidth.toFloat(), mc.displayHeight.toFloat(), 1f)

		if (scale) {
			NanoVG.nvgScale(nvg, sr.scaleFactor.toFloat(), sr.scaleFactor.toFloat())
		}

		task.run()

		GL11.glDisable(GL11.GL_ALPHA_TEST)
		NanoVG.nvgEndFrame(nvg)
		GL11.glPopAttrib()
	}

	fun drawAlphaBar(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Color) {
		drawAlphaBar(x, y, width, height, radius, color.rgb)
	}

	fun drawAlphaBar(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
		val nvgColor = getColor(color)
		val nvgColor2 = getColor(0)
		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x, y, x + width, y, nvgColor2, nvgColor, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawHSBBox(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Color) {
		drawHSBBox(x, y, width, height, radius, color.rgb)
	}

	fun drawHSBBox(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Int) {
		drawRoundedRect(x, y, width, height, radius, color)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
		val nvgColor = getColor(-1)
		val nvgColor2 = getColor(0)
		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x + 8, y + 8, x + width, y, nvgColor, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
		val nvgColor3 = getColor(0)
		val nvgColor4 = getColor(-0x1000000)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x + 8, y + 8, x, y + height, nvgColor3, nvgColor4, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawRect(x: Float, y: Float, width: Float, height: Float, color: Color) {
		drawRect(x, y, width, height, color.rgb)
	}

	fun drawRect(x: Float, y: Float, width: Float, height: Float, color: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRect(nvg, x, y, width, height)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgFill(nvg)
	}

	fun drawRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Color) {
		drawRoundedRect(x, y, width, height, radius, color.rgb)
	}

	fun drawRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, color: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgFill(nvg)
	}

	fun drawRoundedRect(rect: Rect, radius: Float, color: Int) {
		drawRoundedRect(rect.x, rect.y, rect.width, rect.height, radius, color)
	}

	fun drawRoundedRect(rect: Rect, radius: Float, color: Color) {
		drawRoundedRect(rect.x, rect.y, rect.width, rect.height, radius, color)
	}

	fun drawRoundedRectVarying(
		x: Float,
		y: Float,
		width: Float,
		height: Float,
		topLeftRadius: Float,
		topRightRadius: Float,
		bottomLeftRadius: Float,
		bottomRightRadius: Float,
		color: Color,
	) {
		drawRoundedRectVarying(x, y, width, height, topLeftRadius, topRightRadius, bottomLeftRadius, bottomRightRadius, color.rgb)
	}

	fun drawRoundedRectVarying(
		x: Float,
		y: Float,
		width: Float,
		height: Float,
		topLeftRadius: Float,
		topRightRadius: Float,
		bottomLeftRadius: Float,
		bottomRightRadius: Float,
		color: Int,
	) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRectVarying(nvg, x, y, width, height, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgFill(nvg)
	}

	fun drawVerticalGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Color, color2: Color) {
		drawVerticalGradientRect(x, y, width, height, color1.rgb, color2.rgb)
	}

	fun drawVerticalGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Int, color2: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRect(nvg, x, y, width, height)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x, y, x, y + height, nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawHorizontalGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Color, color2: Color) {
		drawHorizontalGradientRect(x, y, width, height, color1.rgb, color2.rgb)
	}

	fun drawHorizontalGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Int, color2: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRect(nvg, x, y, width, height)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x, y, x + width, y, nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Color, color2: Color) {
		drawGradientRect(x, y, width, height, color1.rgb, color2.rgb)
	}

	fun drawGradientRect(x: Float, y: Float, width: Float, height: Float, color1: Int, color2: Int) {
		val tick = ((System.currentTimeMillis() % 3600) / 570f)
		val max = max(width, height)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRect(nvg, x, y, width, height)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x + width / 2 - (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 - (max / 2) * MathUtils.sin(tick.toDouble()), x + width / 2 + (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 + (max + 2f) * MathUtils.sin(tick.toDouble()), nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawGradientRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Color, color2: Color) {
		drawGradientRoundedRect(x, y, width, height, radius, color1.rgb, color2.rgb)
	}

	fun drawGradientRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Int, color2: Int) {
		val tick = ((System.currentTimeMillis() % 3600) / 570f)
		val max = max(width, height)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x + width / 2 - (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 - (max / 2) * MathUtils.sin(tick.toDouble()), x + width / 2 + (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 + (max + 2f) * MathUtils.sin(tick.toDouble()), nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawOutlineRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, strokeWidth: Float, color: Color) {
		drawOutlineRoundedRect(x, y, width, height, radius, strokeWidth, color.rgb)
	}

	fun drawOutlineRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, strokeWidth: Float, color: Int) {
		var radius = radius
		if (radius < 0.5f) {
			radius = 0.5f
		}

		val nvgColor = getColor(color)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x - strokeWidth / 2f, y - strokeWidth / 2f, width + strokeWidth, height + strokeWidth, radius + strokeWidth / 2f)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
		NanoVG.nvgPathWinding(nvg, NanoVG.NVG_HOLE)
		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgFill(nvg)
	}

	fun drawGradientOutlineRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, strokeWidth: Float, color1: Color, color2: Color) {
		drawGradientOutlineRoundedRect(x, y, width, height, radius, strokeWidth, color1.rgb, color2.rgb)
	}

	fun drawGradientOutlineRoundedRect(x: Float, y: Float, width: Float, height: Float, radius: Float, strokeWidth: Float, color1: Int, color2: Int) {
		val tick = ((System.currentTimeMillis() % 3600) / 570f)
		val max = max(width, height)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgStrokeWidth(nvg, strokeWidth)
		NanoVG.nvgStrokePaint(nvg, NanoVG.nvgLinearGradient(nvg, x + width / 2 - (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 - (max / 2) * MathUtils.sin(tick.toDouble()), x + width / 2 + (max / 2) * MathUtils.cos(tick.toDouble()), y + height / 2 + (max + 2f) * MathUtils.sin(tick.toDouble()), nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgStroke(nvg)
	}

	fun drawArrow(x: Float, y: Float, size: Float, angle: Float, color: Color) {
		drawArrow(x, y, size, angle, color.rgb)
	}

	fun drawArrow(x: Float, y: Float, size: Float, angle: Float, color: Int) {
		save()

		NanoVG.nvgBeginPath(nvg)

		val offsetX = (size * cos(Math.toRadians(angle.toDouble()))).toFloat()
		val offsetY = (size * sin(Math.toRadians(angle.toDouble()))).toFloat()

		val diffX = x + (offsetX / 2)
		val diffY = y + (offsetY / 2)

		NanoVG.nvgTranslate(nvg, diffX, diffY)
		NanoVG.nvgRotate(nvg, Math.toRadians(angle.toDouble())
			.toFloat())

		NanoVG.nvgMoveTo(nvg, -size, -size / 2)
		NanoVG.nvgLineTo(nvg, 0f, 0f)
		NanoVG.nvgLineTo(nvg, -size, size / 2)

		NanoVG.nvgStrokeWidth(nvg, 0.8f)
		NanoVG.nvgStrokeColor(nvg, getColor(color))
		NanoVG.nvgStroke(nvg)

		restore()
	}


	@JvmOverloads
	fun drawShadow(x: Float, y: Float, width: Float, height: Float, radius: Float, strength: Int = 7) {
		val bg = getAvailablePaint()

		NanoVG.nvgBoxGradient(nvg, x, y, width, height, radius, (strength * 2).toFloat(), getColor(0x32000000), getColor(0), bg)
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgRect(nvg, x - strength, y - strength, width + strength * 2, height + strength * 2)
		NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
		NanoVG.nvgPathWinding(nvg, NanoVG.NVG_HOLE)
		NanoVG.nvgFillPaint(nvg, bg)
		NanoVG.nvgFill(nvg)
	}

	fun drawGradientShadow(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Color, color2: Color) {
		drawGradientShadow(x, y, width, height, radius, color1.rgb, color2.rgb)
	}

	fun drawGradientShadow(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Int, color2: Int) {
		var alpha = 1

		for (f in 10 downTo 1) {
			drawGradientOutlineRoundedRect(x - (f / 2), y - (f / 2), width + f, height + f, radius + 2, f.toFloat(), ColorUtils.applyAlpha(color1, alpha), ColorUtils.applyAlpha(color2, alpha))

			alpha += 3
		}
	}

	fun drawRoundedGlow(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Color, strength: Int) {
		drawRoundedGlow(x, y, width, height, radius, color1.rgb, strength)
	}

	fun drawRoundedGlow(x: Float, y: Float, width: Float, height: Float, radius: Float, color1: Int, strength: Int) {
		var alpha = 1

		for (f in strength downTo 1) {
			drawGradientOutlineRoundedRect(x - (f / 2), y - (f / 2), width + f, height + f, radius + 2, f.toFloat(), ColorUtils.applyAlpha(color1, alpha), ColorUtils.applyAlpha(color1, alpha))

			alpha += 2
		}
	}

	fun drawCircle(x: Float, y: Float, radius: Float, color: Color) {
		drawCircle(x, y, radius, color.rgb)
	}

	fun drawCircle(x: Float, y: Float, radius: Float, color: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgCircle(nvg, x, y, radius)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgFill(nvg)
	}

	fun drawArc(x: Float, y: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float, color: Color) {
		drawArc(x, y, radius, startAngle, endAngle, strokeWidth, color.rgb)
	}

	fun drawArc(x: Float, y: Float, radius: Float, startAngle: Float, endAngle: Float, strokeWidth: Float, color: Int) {
		val nvgColor = getColor(color)

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgArc(nvg, x, y, radius, Math.toRadians(startAngle.toDouble())
			.toFloat(), Math.toRadians(endAngle.toDouble())
			.toFloat(), NanoVG.NVG_CW)
		NanoVG.nvgStrokeWidth(nvg, strokeWidth)
		NanoVG.nvgStrokeColor(nvg, nvgColor)
		NanoVG.nvgStroke(nvg)
	}

	fun drawGradientCircle(x: Float, y: Float, radius: Float, color1: Color, color2: Color) {
		drawGradientCircle(x, y, radius, color1.rgb, color2.rgb)
	}

	fun drawGradientCircle(x: Float, y: Float, radius: Float, color1: Int, color2: Int) {
		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgCircle(nvg, x, y, radius)

		val nvgColor1 = getColor(color1)
		val nvgColor2 = getColor(color2)

		NanoVG.nvgFillColor(nvg, nvgColor1)
		NanoVG.nvgFillColor(nvg, nvgColor2)

		NanoVG.nvgFillPaint(nvg, NanoVG.nvgLinearGradient(nvg, x, y, radius, radius, nvgColor1, nvgColor2, getAvailablePaint()))
		NanoVG.nvgFill(nvg)
	}

	fun drawHorizontalPalette(x: Float, y: Float, size: Float, spacing: Float, colors: List<Color>) {
		var offsetX = 0f
		for (f in colors) {
			drawRoundedRect(x + offsetX, y, size, size, size / 2f, f.rgb)
			offsetX += spacing
		}
	}

	fun drawVerticalPalette(x: Float, y: Float, size: Float, spacing: Float, colors: List<Color>) {
		var offsetY = 0f
		for (f in colors) {
			drawRoundedRect(x, y + offsetY, size, size, size / 2f, f.rgb)
			offsetY += spacing
		}
	}

	fun fontBlur(blur: Float) {
		NanoVG.nvgFontBlur(nvg, blur)
	}

	fun drawText(text: String, x: Float, y: Float, color: Color, size: Float, font: Font) {
		drawText(text, x, y, color.rgb, size, font)
	}

	fun drawText(text: String, x: Float, y: Float, color: Int, size: Float, font: Font) {
		var y = y
		y += size / 2

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextAlign(nvg, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_MIDDLE)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgText(nvg, x, y, text)
	}

	fun drawBlurredText(text: String, x: Float, y: Float, color: Color, blurRadius: Float, size: Float, align: Int, font: Font) {
		drawBlurredText(text, x, y, color.rgb, blurRadius, size, align, font)
	}

	fun drawBlurredText(text: String, x: Float, y: Float, color: Int, blurRadius: Float, size: Float, align: Int, font: Font) { //        y += size / 2;

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgFontBlur(nvg, blurRadius)
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextAlign(nvg, align)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgText(nvg, x, y, text)
		NanoVG.nvgFontBlur(nvg, 0f)
	}

	fun drawTextWithShadow(text: String, x: Float, y: Float, color: Int, blurRadius: Float, size: Float, font: Font) {
		save()
		fontBlur(blurRadius)
		drawText(text, x, y, 0x62000000, size, font)
		fontBlur(0f)
		restore()
		drawText(text, x, y, color, size, font)
	}

	fun drawCenteredTextWithShadow(text: String, x: Float, y: Float, color: Int, blurRadius: Float, size: Float, font: Font) {
		save()
		fontBlur(blurRadius)
		drawCenteredText(text, x, y, 0x62000000, size, font)
		fontBlur(0f)
		restore()
		drawCenteredText(text, x, y, color, size, font)
	}

	fun drawTextGlowing(text: String, x: Float, y: Float, color: Color, blurRadius: Float, size: Float, font: Font) {
		drawTextGlowing(text, x, y, color.rgb, blurRadius, size, font)
	}

	fun drawTextGlowing(text: String, x: Float, y: Float, color: Int, blurRadius: Float, size: Float, font: Font) {
		drawTextGlowingBg(text, x, y, color, size, blurRadius, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_MIDDLE, font)
		drawText(text, x, y, color, size, font)
	}

	fun drawCenteredTextGlowing(text: String, x: Float, y: Float, color: Color, blurRadius: Float, size: Float, font: Font) {
		drawCenteredTextGlowing(text, x, y, color.rgb, blurRadius, size, font)
	}

	fun drawCenteredTextGlowing(text: String, x: Float, y: Float, color: Int, blurRadius: Float, size: Float, font: Font) {
		drawTextGlowingBg(text, x, y, color, size, blurRadius, NanoVG.NVG_ALIGN_CENTER or NanoVG.NVG_ALIGN_MIDDLE, font)
		drawCenteredText(text, x, y, color, size, font)
	}

	private fun drawTextGlowingBg(text: String, x: Float, y: Float, color: Color, size: Float, blurRadius: Float, align: Int, font: Font) {
		drawTextGlowingBg(text, x, y, color.rgb, size, blurRadius, align, font)
	}

	private fun drawTextGlowingBg(text: String, x: Float, y: Float, color: Int, size: Float, blurRadius: Float, align: Int, font: Font) {
		var y = y
		y += size / 2

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextAlign(nvg, align)
		val nvgColor = getColor(color)
		NanoVG.nvgFillColor(nvg, nvgColor)
		save()
		fontBlur(blurRadius)
		NanoVG.nvgText(nvg, x, y, text)
		restore()
	}


	fun drawTextBox(text: String, x: Float, y: Float, maxWidth: Float, color: Color, size: Float, font: Font) {
		drawTextBox(text, x, y, maxWidth, color.rgb, size, font)
	}

	fun drawTextBox(text: String, x: Float, y: Float, maxWidth: Float, color: Int, size: Float, font: Font) {
		var y = y
		y += size / 2

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextAlign(nvg, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_MIDDLE)
		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgTextBox(nvg, x, y, maxWidth, text)
	}


	fun drawCenteredText(text: String, x: Float, y: Float, color: Color, size: Float, font: Font) {
		drawCenteredText(text, x, y, color.rgb, size, font)
	}

	fun drawCenteredText(text: String, x: Float, y: Float, color: Int, size: Float, font: Font) {
		//        y += size / 2;

		NanoVG.nvgBeginPath(nvg)
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextAlign(nvg, NanoVG.NVG_ALIGN_CENTER or NanoVG.NVG_ALIGN_MIDDLE)

		val nvgColor = getColor(color)

		NanoVG.nvgFillColor(nvg, nvgColor)
		NanoVG.nvgText(nvg, x, y, text)
	}

	/** Draws an icon inside a size x size box whose top-left corner is (x, y). */
	fun drawIcon(icon: String, x: Float, y: Float, color: Color, size: Float) {
		drawIcon(icon, x, y, color.rgb, size)
	}

	fun drawIcon(icon: String, x: Float, y: Float, color: Int, size: Float) {
		drawText(icon, x, y, color, size, Fonts.LUCIDE)
	}


	/** Draws an icon centered on (x, y). */
	fun drawCenteredIcon(icon: String, x: Float, y: Float, color: Color, size: Float) {
		drawCenteredIcon(icon, x, y, color.rgb, size)
	}

	fun drawCenteredIcon(icon: String, x: Float, y: Float, color: Int, size: Float) {
		drawCenteredText(icon, x, y, color, size, Fonts.LUCIDE)
	}

	fun getTextWidth(text: String, size: Float, font: Font): Float {
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextBounds(nvg, 0f, 0f, text, f4Buff)
		NanoVG.nvgTextAlign(nvg, NanoVG.NVG_ALIGN_LEFT or NanoVG.NVG_ALIGN_MIDDLE)

		return f4Buff.get(2) - f4Buff.get(0)
	}


	fun getTextHeight(text: String, size: Float, font: Font): Float {
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextBounds(nvg, 0f, 0f, text, f4Buff)

		return f4Buff.get(3) - f4Buff.get(1)
	}

	fun getTextBoxHeight(text: String, size: Float, font: Font, maxWidth: Float): Float {
		NanoVG.nvgFontSize(nvg, size)
		NanoVG.nvgFontFace(nvg, font.name)
		NanoVG.nvgTextBoxBounds(nvg, 0f, 0f, maxWidth, text, f4Buff)

		return f4Buff.get(3) - f4Buff.get(1)
	}

	fun getLimitText(inputText: String, fontSize: Float, font: Font, width: Float): String {
		var text = inputText
		var isInRange = false
		var isRemoved = false

		while (!isInRange) {
			if (getTextWidth(text, fontSize, font) > width) {
				text = text.substring(0, text.length - 1)
				isRemoved = true
			} else {
				isInRange = true
			}
		}

		return text + (if (isRemoved) "..." else "")
	}

	fun drawSvg(location: ResourceLocation, x: Float, y: Float, width: Float, height: Float, color: Color) {
		drawSvg(location, x, y, width, height, color.rgb)
	}

	fun drawSvg(location: ResourceLocation, x: Float, y: Float, width: Float, height: Float, color: Int) {
		if (assetManager.loadSvg(nvg, location, width, height)) {
			val imagePaint = getAvailablePaint()

			val image = assetManager.getSvg(location, width, height)

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, 1f, imagePaint)

			imagePaint.innerColor(getColor(color))
			imagePaint.outerColor(getColor(color))

			NanoVG.nvgRect(nvg, x, y, width, height)
			NanoVG.nvgFillPaint(nvg, imagePaint)
			NanoVG.nvgFill(nvg)
		}
	}

	fun drawImage(location: ResourceLocation, rect: Rect) {
		drawImage(location, rect.x, rect.y, rect.width, rect.height)
	}

	fun drawImage(location: ResourceLocation, x: Float, y: Float, width: Float, height: Float) {
		if (assetManager.loadImage(nvg, location)) {
			val imagePaint = getAvailablePaint()

			val image = assetManager.getImage(location)

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, 1f, imagePaint)

			NanoVG.nvgRect(nvg, x, y, width, height)
			NanoVG.nvgFillPaint(nvg, imagePaint)
			NanoVG.nvgFill(nvg)
		}
	}

	fun drawImage(file: File, rect: Rect) {
		drawImage(file, rect.x, rect.y, rect.width, rect.height)
	}

	fun drawImage(file: File, x: Float, y: Float, width: Float, height: Float) {
		if (assetManager.loadImage(nvg, file)) {
			val imagePaint = getAvailablePaint()

			val image = assetManager.getImage(file)

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, 1f, imagePaint)

			NanoVG.nvgRect(nvg, x, y, width, height)
			NanoVG.nvgFillPaint(nvg, imagePaint)
			NanoVG.nvgFill(nvg)
		}
	}

	@JvmOverloads
	fun drawImage(texture: Int, x: Float, y: Float, width: Float, height: Float, alpha: Float = 1.0f, flags: Int = 0) {
		if (assetManager.loadImage(nvg, texture, width, height, flags)) {
			val image = assetManager.getImage(texture)

			val p = getAvailablePaint()

			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, alpha, p)
			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgRect(nvg, x, y, width, height)
			NanoVG.nvgFillPaint(nvg, p)
			NanoVG.nvgFill(nvg)
			NanoVG.nvgClosePath(nvg)
		}
	}

	@JvmOverloads
	fun drawRoundedImage(texture: Int, x: Float, y: Float, width: Float, height: Float, radius: Float, alpha: Float = 1.0f) {
		if (assetManager.loadImage(nvg, texture, width, height)) {
			val image = assetManager.getImage(texture)

			val p = getAvailablePaint()

			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, alpha, p)
			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
			NanoVG.nvgFillPaint(nvg, p)
			NanoVG.nvgFill(nvg)
			NanoVG.nvgClosePath(nvg)
		}
	}


	@JvmOverloads
	fun drawPlayerHead(location: ResourceLocation?, x: Float, y: Float, width: Float, height: Float, radius: Float, alpha: Float = 1.0f) {
		if (location == null || mc.textureManager.getTexture(location) == null) {
			return
		}

		val texture = mc.textureManager.getTexture(location).glTextureId

		if (assetManager.loadImage(nvg, texture, width, height)) {
			val image = assetManager.getImage(texture)

			val p = getAvailablePaint()

			val sizeMultiplier = 8f

			NanoVG.nvgImagePattern(nvg, x - width / 4 * sizeMultiplier / 2, y - height / 4 * sizeMultiplier / 2, width * sizeMultiplier, height * sizeMultiplier, 0f, image, alpha, p)
			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
			NanoVG.nvgFillPaint(nvg, p)
			NanoVG.nvgFill(nvg)
			NanoVG.nvgClosePath(nvg)

			NanoVG.nvgImagePattern(nvg, x - width * 3.25f * sizeMultiplier / 2, y - height / 4 * sizeMultiplier / 2, width * sizeMultiplier, height * sizeMultiplier, 0f, image, alpha, p)
			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
			NanoVG.nvgFillPaint(nvg, p)
			NanoVG.nvgFill(nvg)
			NanoVG.nvgClosePath(nvg)
		}
	}

	@JvmOverloads
	fun drawRoundedImage(location: ResourceLocation, x: Float, y: Float, width: Float, height: Float, radius: Float, alpha: Float = 1.0f) {
		if (assetManager.loadImage(nvg, location)) {
			val imagePaint = getAvailablePaint()

			val image = assetManager.getImage(location)

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, alpha, imagePaint)

			NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
			NanoVG.nvgFillPaint(nvg, imagePaint)
			NanoVG.nvgFill(nvg)
		}
	}

	@JvmOverloads
	fun drawRoundedImage(file: File, x: Float, y: Float, width: Float, height: Float, radius: Float, alpha: Float = 1.0f) {
		if (assetManager.loadImage(nvg, file)) {
			val imagePaint = getAvailablePaint()

			val image = assetManager.getImage(file)

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, x, y, width, height, 0f, image, alpha, imagePaint)

			NanoVG.nvgRoundedRect(nvg, x, y, width, height, radius)
			NanoVG.nvgFillPaint(nvg, imagePaint)
			NanoVG.nvgFill(nvg)
		}
	}

	fun drawCardShell(x: Float, y: Float, width: Float, height: Float, radius: Float, shadowStrength: Int, strokeWidth: Float, color: Color, outlineColor: Color) {
		drawShadow(x, y, width, height, radius, shadowStrength)
		drawRoundedRect(x, y, width, height, radius, ColorUtils.applyAlpha(color, 250))
		drawOutlineRoundedRect(x, y, width, height, radius, strokeWidth, ColorUtils.applyAlpha(outlineColor, 230))
	}

	/** Stateless version of the settings toggle, driven by a 0..1 progress. Size is 34x16 at scale 1. */
	fun drawToggle(x: Float, y: Float, scale: Float, progress: Float, color1: Color, color2: Color, trackColor: Color, knobColor: Color) {
		val alpha = (progress * 255).toInt().coerceIn(0, 255)
		val knobX = x + (2.5f + 18f * progress) * scale
		val knobY = y + 2.5f * scale
		val knobSize = 11 * scale

		drawRoundedRect(x, y, 34 * scale, 16 * scale, 7 * scale, trackColor)
		drawGradientRoundedRect(x, y, 34 * scale, 16 * scale, 7.4f * scale, ColorUtils.applyAlpha(color1, alpha), ColorUtils.applyAlpha(color2, alpha))
		drawRoundedRect(knobX, knobY, knobSize, knobSize, knobSize / 2, knobColor)
		drawRoundedRect(knobX, knobY, knobSize, knobSize, knobSize / 2, ColorUtils.applyAlpha(Color.WHITE, alpha))
	}

	@JvmOverloads
	fun drawScrollbar(x: Float, y: Float, width: Float, viewHeight: Float, contentHeight: Float, scrollOffset: Float, trackColor: Color, thumbColor: Color, minThumbHeight: Float = 16f) {
		if (viewHeight <= 0f || contentHeight <= viewHeight) return

		val thumbHeight = max(viewHeight * viewHeight / contentHeight, minThumbHeight).coerceAtMost(viewHeight)
		val progress = (scrollOffset / (contentHeight - viewHeight)).coerceIn(0f, 1f)

		drawRoundedRect(x, y, width, viewHeight, width / 2f, trackColor)
		drawRoundedRect(x, y + (viewHeight - thumbHeight) * progress, width, thumbHeight, width / 2f, thumbColor)
	}

	fun loadImage(file: File) {
		assetManager.loadImage(nvg, file)
	}

	fun loadImage(location: ResourceLocation) {
		assetManager.loadImage(nvg, location)
	}

	fun save() {
		NanoVG.nvgSave(nvg)
	}

	fun restore() {
		NanoVG.nvgRestore(nvg)
	}

	private fun getUnicodeCharWidth(c: Char): Int {
		if (c == '§') return -1
		if (c == ' ') return 4

		val entry = glyphWidth[c.code].toInt() and 0xFF
		if (entry == 0) return 0

		var left = entry ushr 4
		var right = entry and 0x0F

		if (right > 7) {
			right = 15
			left = 0
		}

		++right
		return (right - left) / 2 + 1
	}

	private fun getCharWidth(c: Char, unicodeFlag: Boolean, defaultWidth: Int): Int {
		if (c == '\u00A7') return -1
		if (c == ' ') return 4

		if (!unicodeFlag && c.code > 0 && defaultWidth >= 0) {
			return defaultWidth
		}

		return getUnicodeCharWidth(c)
	}


	fun drawVanillaText(text: String, posX: Float, posY: Float, color: Int, size: Float, italicStyle: Boolean, ascii: Boolean) {
		var x = posX
		var y = posY

		val scale = size / 8.0f
		val lineHeight = 9.0f * scale
		val italic = if (italicStyle) scale else 0.0f

		val atlasScale = 0.5f * scale
		val patternSize = 128.0f * scale

		val tint = NVGColor.create()
		NanoVG.nvgRGBA(((color shr 16) and 0xFF).toByte(), ((color shr 8) and 0xFF).toByte(), (color and 0xFF).toByte(), ((color shr 24) and 0xFF).toByte(), tint)

		val paint = getAvailablePaint()

		val asciiLoc = ResourceLocation("textures/font/ascii.png")

		var asciiImage = -1

		if (ascii) {
			if (!assetManager.loadImage(nvg, asciiLoc, NanoVG.NVG_IMAGE_NEAREST)) {
				return
			}

			asciiImage = assetManager.getImage(asciiLoc)
		}

		for (c in text.toCharArray()) {
			if (c == '\n') {
				x = posX
				y += lineHeight
				continue
			}

			if (c == '\r') continue

			if (c == '\u00A7' && text.length > 1) {
				continue
			}

			if (c == ' ') {
				x += 4.0f * scale
				continue
			}

			if (ascii && c.code < 256) {
				val index = c.code and 0xFF

				val cellX = (index % 16) * 8
				val cellY = (index / 16) * 8

				val glyphWidthPx = (mc.fontRendererObj as IFontRenderer).charWidth()[index] * scale
				val glyphHeightPx = 7.99f * scale

				val patternX = x - cellX * scale
				val patternY = y - cellY * scale

				NanoVG.nvgBeginPath(nvg)

				NanoVG.nvgImagePattern(nvg, patternX, patternY, 128.0f * scale, 128.0f * scale, 0.0f, asciiImage, 1.0f, paint)

				paint.innerColor(tint)
				paint.outerColor(tint)

				NanoVG.nvgRect(nvg, x + italic, y, glyphWidthPx, glyphHeightPx)

				NanoVG.nvgFillPaint(nvg, paint)
				NanoVG.nvgFill(nvg)

				x += (mc.fontRendererObj as IFontRenderer).charWidth()[index] * scale
				continue
			}

			val glyph: UnicodeGlyph = UnicodeGlyph.from(c, glyphWidth) ?: continue

			val loc = ResourceLocation(String.format("textures/font/unicode_page_%02x.png", glyph.page))

			if (!assetManager.loadImage(nvg, loc, NanoVG.NVG_IMAGE_NEAREST)) {
				continue
			}

			val image = assetManager.getImage(loc)

			val cellX = (c.code % 16) * 16
			val cellY = ((c.code and 255) / 16) * 16

			val entry = glyphWidth[c.code].toInt() and 0xFF
			val left = entry ushr 4

			val patternX = x - (cellX + left) * atlasScale
			val patternY = y - cellY * atlasScale

			val glyphWidthPx: Float = glyph.width * atlasScale
			val glyphHeightPx = 7.99f * scale

			NanoVG.nvgBeginPath(nvg)
			NanoVG.nvgImagePattern(nvg, patternX, patternY, patternSize, patternSize, 0.0f, image, 1.0f, paint)
			paint.innerColor(tint)
			paint.outerColor(tint)
			NanoVG.nvgRect(nvg, x + italic, y, glyphWidthPx, glyphHeightPx)
			NanoVG.nvgFillPaint(nvg, paint)
			NanoVG.nvgFill(nvg)

			x += glyph.advance * scale
		}
	}

	fun scale(x: Float, y: Float, scale: Float) {
		NanoVG.nvgTranslate(nvg, x, y)
		NanoVG.nvgScale(nvg, scale, scale)
		NanoVG.nvgTranslate(nvg, -x, -y)
	}

	fun scale(x: Float, y: Float, width: Float, height: Float, scale: Float) {
		NanoVG.nvgTranslate(nvg, (x + (x + width)) / 2, (y + (y + height)) / 2)
		NanoVG.nvgScale(nvg, scale, scale)
		NanoVG.nvgTranslate(nvg, -(x + (x + width)) / 2, -(y + (y + height)) / 2)
	}

	fun rotate(x: Float, y: Float, width: Float, height: Float, angle: Float) {
		NanoVG.nvgTranslate(nvg, (x + (x + width)) / 2, (y + (y + height)) / 2)
		NanoVG.nvgRotate(nvg, angle)
		NanoVG.nvgTranslate(nvg, -(x + (x + width)) / 2, -(y + (y + height)) / 2)
	}

	fun translate(x: Float, y: Float) {
		NanoVG.nvgTranslate(nvg, x, y)
	}

	fun setAlpha(alpha: Float) {
		NanoVG.nvgGlobalAlpha(nvg, alpha)
	}

	fun scissor(x: Float, y: Float, width: Float, height: Float) {
		NanoVG.nvgScissor(nvg, x, y, width, height)
	}

	fun resetScissor() {
		NanoVG.nvgResetScissor(nvg)
	}

	fun intersectScissor(x: Float, y: Float, width: Float, height: Float) {
		NanoVG.nvgIntersectScissor(nvg, x, y, width, height)
	}

	fun getAssetManager(): AssetManager = assetManager

	fun getContext(): Long = nvg


	class UnicodeGlyph {
		internal val page: Int
		internal val u0: Float
		internal val v0: Float
		internal val u1: Float
		internal val v1: Float

		internal val width: Float
		internal val advance: Float

		constructor(page: Int, u0: Float, v0: Float, u1: Float, v1: Float, width: Float, advance: Float) {
			this.page = page
			this.u0 = u0
			this.v0 = v0
			this.u1 = u1
			this.v1 = v1
			this.width = width
			this.advance = advance
		}

		companion object {
			fun from(c: Char, glyphSizes: ByteArray): UnicodeGlyph? {
				val entry = glyphSizes[c.code].toInt() and 0xFF

				if (entry == 0) {
					return null
				}

				val left = (entry ushr 4) and 0x0F
				val right = entry and 0x0F

				val f = left.toFloat()
				val f1 = right + 1.0f

				val cellX = (c.code % 16) * 16
				val cellY = ((c.code and 255) / 16) * 16

				val x = cellX + f
				val y = cellY.toFloat()

				val width = f1 - f - 0.02f

				return UnicodeGlyph(c.code / 256, x / 256.0f, y / 256.0f, (x + width) / 256.0f, (y + 15.98f) / 256.0f, width, (f1 - f) / 2.0f + 1.0f)
			}

		}
	}
}
