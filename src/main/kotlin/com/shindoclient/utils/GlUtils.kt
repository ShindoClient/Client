package com.shindoclient.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.shader.Framebuffer
import java.nio.ByteBuffer

object GlUtils {
    private val mc: Minecraft = Minecraft.getMinecraft()

    fun bindTexture(texture: Int) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture)
    }

    fun getTexImage(i: Int, j: Int, k: Int, l: Int, m: ByteBuffer) {
        GL11.glGetTexImage(i, j, k, l, m)
    }

    fun pixelStore(i: Int, j: Int) {
        GL11.glPixelStorei(i, j)
    }

    fun startScale(x: Float, y: Float, scale: Float) {
        GlStateManager.pushMatrix()
        GlStateManager.translate(x, y, 0f)
        GlStateManager.scale(scale, scale, 1f)
        GlStateManager.translate(-x, -y, 0f)
    }

    fun startScale(x: Float, y: Float, width: Float, height: Float, scale: Float) {
        GlStateManager.pushMatrix()
        GlStateManager.translate((x + (x + width)) / 2, (y + (y + height)) / 2, 0f)
        GlStateManager.scale(scale, scale, 1f)
        GlStateManager.translate(-(x + (x + width)) / 2, -(y + (y + height)) / 2, 0f)
    }

    fun stopScale() {
        GlStateManager.popMatrix()
    }

    fun startTranslate(x: Float, y: Float) {
        GlStateManager.pushMatrix()
        GlStateManager.translate(x, y, 0f)
    }

    fun stopTranslate() {
        GlStateManager.popMatrix()
    }

    fun createFrameBuffer(framebuffer: Framebuffer?): Framebuffer {
        if (framebuffer == null || framebuffer.framebufferWidth != mc.displayWidth || framebuffer.framebufferHeight != mc.displayHeight) {
            framebuffer?.deleteFramebuffer()
            return Framebuffer(mc.displayWidth, mc.displayHeight, true)
        }
        return framebuffer
    }

    fun setAlphaLimit(limit: Float) {
        GlStateManager.enableAlpha()
        GlStateManager.alphaFunc(GL11.GL_GREATER, (limit * .01).toFloat())
    }
}
