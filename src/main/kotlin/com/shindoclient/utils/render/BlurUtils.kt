package com.shindoclient.utils.render

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.client.shader.Framebuffer
import net.minecraft.client.shader.ShaderGroup
import com.shindoclient.injection.interfaces.IMixinShaderGroup
import com.shindoclient.injection.interfaces.IMixinMinecraft
import net.minecraft.util.ResourceLocation
import java.lang.Exception

object BlurUtils {
    private val mc: Minecraft = Minecraft.getMinecraft()

    private var blurShader: ShaderGroup? = null
    private var buffer: Framebuffer? = null

    private var lastScale = 0f
    private var lastScaleWidth = 0f
    private var lastScaleHeight = 0f

    private fun reinitShader() {
        try {
            buffer = Framebuffer(mc.displayWidth, mc.displayHeight, true)
            buffer!!.setFramebufferColor(0.0f, 0.0f, 0.0f, 0.0f)
            blurShader = ShaderGroup(mc.textureManager, mc.resourceManager, mc.framebuffer, ResourceLocation("shaders/post/blurArea.json"))
            blurShader!!.createBindFramebuffers(mc.displayWidth, mc.displayHeight)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun drawBlurScreen(radius: Float) {
        val sr = ScaledResolution(mc)

        val factor = sr.scaleFactor
        val factor2 = sr.scaledWidth
        val factor3 = sr.scaledHeight
        val x = 0
        val y = 0
        val width = sr.scaledWidth
        val height = sr.scaledHeight

        if (lastScale != factor.toFloat() || lastScaleWidth != factor2.toFloat() || lastScaleHeight != factor3.toFloat()) {
            reinitShader()
        }

        lastScale = factor.toFloat()
        lastScaleWidth = factor2.toFloat()
        lastScaleHeight = factor3.toFloat()

        (blurShader as IMixinShaderGroup).getListShaders()[0].shaderManager.getShaderUniform("BlurXY")
            .set(x * (sr.scaleFactor / 2.0f), (factor3 - height) * (sr.scaleFactor / 2.0f))
        (blurShader as IMixinShaderGroup).getListShaders()[1].shaderManager.getShaderUniform("BlurXY")
            .set(x * (sr.scaleFactor / 2.0f), (factor3 - height) * (sr.scaleFactor / 2.0f))
        (blurShader as IMixinShaderGroup).getListShaders()[0].shaderManager.getShaderUniform("BlurCoord")
            .set((width - x) * (sr.scaleFactor / 2.0f), (height - y) * (sr.scaleFactor / 2.0f))
        (blurShader as IMixinShaderGroup).getListShaders()[1].shaderManager.getShaderUniform("BlurCoord")
            .set((width - x) * (sr.scaleFactor / 2.0f), (height - y) * (sr.scaleFactor / 2.0f))
        (blurShader as IMixinShaderGroup).getListShaders()[0].shaderManager.getShaderUniform("Radius").set(radius)
        (blurShader as IMixinShaderGroup).getListShaders()[1].shaderManager.getShaderUniform("Radius").set(radius)
        blurShader!!.loadShaderGroup((mc as IMixinMinecraft).getTimer().renderPartialTicks)
        mc.framebuffer.bindFramebuffer(true)
    }
}
