package com.shindoclient.utils.render

import com.shindoclient.utils.ColorUtils
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.item.ItemStack
import net.minecraft.client.renderer.RenderHelper
import java.awt.Color
import kotlin.math.cos
import kotlin.math.sin

object RenderUtils {
    private val mc: Minecraft = Minecraft.getMinecraft()

    fun connectPoints(xOne: Float, yOne: Float, xTwo: Float, yTwo: Float) {
        GL11.glPushMatrix()
        GL11.glEnable(GL11.GL_LINE_SMOOTH)
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 0.8f)
        GL11.glDisable(GL11.GL_TEXTURE_2D)
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
        GL11.glEnable(GL11.GL_BLEND)
        GL11.glLineWidth(0.5f)
        GL11.glBegin(GL11.GL_LINES)
        GL11.glVertex2f(xOne, yOne)
        GL11.glVertex2f(xTwo, yTwo)
        GL11.glEnd()
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f)
        GL11.glDisable(GL11.GL_LINE_SMOOTH)
        GL11.glEnable(GL11.GL_TEXTURE_2D)
        GL11.glPopMatrix()
    }

    fun drawCircle(x: Float, y: Float, radius: Float, color: Int) {
        val alpha = (color shr 24 and 0xFF) / 255.0f
        val red = (color shr 16 and 0xFF) / 255.0f
        val green = (color shr 8 and 0xFF) / 255.0f
        val blue = (color and 0xFF) / 255.0f

        GL11.glColor4f(red, green, blue, alpha)
        GL11.glEnable(GL11.GL_BLEND)
        GL11.glDisable(GL11.GL_TEXTURE_2D)
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
        GL11.glEnable(GL11.GL_LINE_SMOOTH)
        GL11.glPushMatrix()
        GL11.glLineWidth(1f)
        GL11.glBegin(GL11.GL_POLYGON)

        for (i in 0..360) {
            GL11.glVertex2d(x + sin(i * Math.PI / 180.0) * radius, y + cos(i * Math.PI / 180.0) * radius)
        }

        GL11.glEnd()
        GL11.glPopMatrix()
        GL11.glEnable(GL11.GL_TEXTURE_2D)
        GL11.glDisable(GL11.GL_LINE_SMOOTH)
        GL11.glColor4f(1f, 1f, 1f, 1f)
    }

    fun drawItemStack(stack: ItemStack?, x: Int, y: Int) {
        GlStateManager.pushMatrix()
        RenderHelper.enableGUIStandardItemLighting()
        GlStateManager.disableAlpha()
        GlStateManager.clear(256)
        mc.renderItem.zLevel = -150.0f
        GlStateManager.disableLighting()
        GlStateManager.disableDepth()
        GlStateManager.disableBlend()
        GlStateManager.enableLighting()
        GlStateManager.enableDepth()
        GlStateManager.disableLighting()
        GlStateManager.disableDepth()
        GlStateManager.disableTexture2D()
        GlStateManager.disableAlpha()
        GlStateManager.disableBlend()
        GlStateManager.enableBlend()
        GlStateManager.enableAlpha()
        GlStateManager.enableTexture2D()
        GlStateManager.enableLighting()
        GlStateManager.enableDepth()
        mc.renderItem.renderItemIntoGUI(stack, x, y)
        mc.renderItem.renderItemOverlayIntoGUI(mc.fontRendererObj, stack, x, y, null)
        mc.renderItem.zLevel = 0.0f
        GlStateManager.enableAlpha()
        RenderHelper.disableStandardItemLighting()
        GlStateManager.popMatrix()
    }

    fun drawScaledCustomSizeModalRect(
        x: Double,
        y: Double,
        u: Float,
        v: Float,
        uWidth: Int,
        vHeight: Int,
        width: Double,
        height: Double,
        tileWidth: Float,
        tileHeight: Float
    ) {
        val f = 1.0f / tileWidth
        val f1 = 1.0f / tileHeight
        val tessellator = Tessellator.getInstance()
        val worldrenderer = tessellator.worldRenderer
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX)
        worldrenderer.pos(x, (y + height), 0.0).tex((u * f).toDouble(), ((v + vHeight.toFloat()) * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width), (y + height), 0.0).tex(((u + uWidth.toFloat()) * f).toDouble(), ((v + vHeight.toFloat()) * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width), y, 0.0).tex(((u + uWidth.toFloat()) * f).toDouble(), (v * f1).toDouble()).endVertex()
        worldrenderer.pos(x, y, 0.0).tex((u * f).toDouble(), (v * f1).toDouble()).endVertex()
        tessellator.draw()
    }

    fun drawRect(x: Float, y: Float, width: Float, height: Float, color: Color) {
        GL11.glEnable(3042)
        GL11.glDisable(3553)
        GL11.glBlendFunc(770, 771)
        GL11.glEnable(2848)

        GL11.glPushMatrix()
        ColorUtils.setColor(color.rgb)
        GL11.glBegin(7)
        GL11.glVertex2d((x + width).toDouble(), y.toDouble())
        GL11.glVertex2d(x.toDouble(), y.toDouble())
        GL11.glVertex2d(x.toDouble(), (y + height).toDouble())
        GL11.glVertex2d((x + width).toDouble(), (y + height).toDouble())
        GL11.glEnd()
        GL11.glPopMatrix()

        GL11.glEnable(3553)
        GL11.glDisable(3042)
        GL11.glDisable(2848)
        GlStateManager.enableTexture2D()
        GlStateManager.disableBlend()
        ColorUtils.resetColor()
    }

    fun drawOutline(x: Float, y: Float, width: Float, height: Float, lineWidth: Float, color: Color) {
        GL11.glEnable(3042)
        GL11.glDisable(3553)
        GL11.glBlendFunc(770, 771)
        GL11.glEnable(2848)

        GL11.glPushMatrix()
        ColorUtils.setColor(color.rgb)
        GL11.glLineWidth(lineWidth)
        GL11.glBegin(1)
        GL11.glVertex2d(x.toDouble(), y.toDouble())
        GL11.glVertex2d(x.toDouble(), (y + height).toDouble())
        GL11.glVertex2d((x + width).toDouble(), (y + height).toDouble())
        GL11.glVertex2d((x + width).toDouble(), y.toDouble())
        GL11.glVertex2d(x.toDouble(), y.toDouble())
        GL11.glVertex2d((x + width).toDouble(), y.toDouble())
        GL11.glVertex2d(x.toDouble(), (y + height).toDouble())
        GL11.glVertex2d((x + width).toDouble(), (y + height).toDouble())
        GL11.glEnd()
        GL11.glPopMatrix()

        GL11.glEnable(3553)
        GL11.glDisable(3042)
        GL11.glDisable(2848)
        GlStateManager.enableTexture2D()
        GlStateManager.disableBlend()
        ColorUtils.resetColor()
    }

    fun drawTexturedModalRect(x: Int, y: Int, textureX: Int, textureY: Int, width: Int, height: Int) {
        val f = 0.00390625f
        val f1 = 0.00390625f
        val tessellator = Tessellator.getInstance()
        val worldrenderer = tessellator.worldRenderer
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX)
        worldrenderer.pos((x + 0).toDouble(), (y + height).toDouble(), 0.0)
            .tex(((textureX + 0).toFloat() * f).toDouble(), ((textureY + height).toFloat() * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width).toDouble(), (y + height).toDouble(), 0.0)
            .tex(((textureX + width).toFloat() * f).toDouble(), ((textureY + height).toFloat() * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width).toDouble(), (y + 0).toDouble(), 0.0)
            .tex(((textureX + width).toFloat() * f).toDouble(), ((textureY + 0).toFloat() * f1).toDouble()).endVertex()
        worldrenderer.pos((x + 0).toDouble(), (y + 0).toDouble(), 0.0)
            .tex(((textureX + 0).toFloat() * f).toDouble(), ((textureY + 0).toFloat() * f1).toDouble()).endVertex()
        tessellator.draw()
    }

    fun drawQuads(x: Float, y: Float, width: Float, height: Float) {
        GL11.glBegin(GL11.GL_QUADS)
        GL11.glTexCoord2f(0f, 0f)
        GL11.glVertex2f(x, y)
        GL11.glTexCoord2f(0f, 1f)
        GL11.glVertex2f(x, y + height)
        GL11.glTexCoord2f(1f, 1f)
        GL11.glVertex2f(x + width, y + height)
        GL11.glTexCoord2f(1f, 0f)
        GL11.glVertex2f(x + width, y)
        GL11.glEnd()
    }

    fun drawModalRectWithCustomSizedTexture(x: Float, y: Float, u: Float, v: Float, width: Int, height: Int, textureWidth: Float, textureHeight: Float) {
        val f = 1.0f / textureWidth
        val f1 = 1.0f / textureHeight
        val tessellator = Tessellator.getInstance()
        val worldrenderer = tessellator.worldRenderer
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_TEX)
        worldrenderer.pos(x.toDouble(), (y + height).toDouble(), 0.0).tex((u * f).toDouble(), ((v + height.toFloat()) * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width).toDouble(), (y + height).toDouble(), 0.0)
            .tex(((u + width.toFloat()) * f).toDouble(), ((v + height.toFloat()) * f1).toDouble()).endVertex()
        worldrenderer.pos((x + width).toDouble(), y.toDouble(), 0.0).tex(((u + width.toFloat()) * f).toDouble(), (v * f1).toDouble()).endVertex()
        worldrenderer.pos(x.toDouble(), y.toDouble(), 0.0).tex((u * f).toDouble(), (v * f1).toDouble()).endVertex()
        tessellator.draw()
    }
}
