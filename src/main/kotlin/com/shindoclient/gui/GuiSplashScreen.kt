package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.animation.normal.other.DecelerateAnimation
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.shader.Framebuffer
import com.shindoclient.utils.GlUtils
import com.shindoclient.animation.normal.Direction
import java.awt.Color

class GuiSplashScreen {
    private val mc: Minecraft = Minecraft.getMinecraft()

    private var framebuffer: Framebuffer? = null

    private var fadeAnimation: Animation? = null

    fun draw() {
        framebuffer = GlUtils.createFrameBuffer(framebuffer)

        val sr = ScaledResolution(mc)
        val scaleFactor = sr.getScaleFactor()
        val nvg = NanoVGManager()

        if (fadeAnimation == null) {
            fadeAnimation = DecelerateAnimation(1000, 1.0)
            fadeAnimation!!.setDirection(Direction.FORWARDS)
            fadeAnimation!!.reset()
        }

        mc.updateDisplay()

        while (!fadeAnimation!!.isDone(Direction.FORWARDS)) {
            framebuffer!!.framebufferClear()
            framebuffer!!.bindFramebuffer(true)

            GlStateManager.matrixMode(GL11.GL_PROJECTION)
            GlStateManager.loadIdentity()
            GlStateManager.ortho(0.0, sr.getScaledWidth().toDouble(), sr.getScaledHeight().toDouble(), 0.0, 1000.0, 3000.0)
            GlStateManager.matrixMode(GL11.GL_MODELVIEW)
            GlStateManager.loadIdentity()
            GlStateManager.translate(0.0f, 0.0f, -2000.0f)
            GlStateManager.disableLighting()
            GlStateManager.disableFog()
            GlStateManager.disableDepth()
            GlStateManager.enableTexture2D()

            GlStateManager.color(0f, 0f, 0f, 0f)
            GlStateManager.enableBlend()
            GlStateManager.enableAlpha()
            GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)

            nvg.setupAndDraw(Runnable {
                nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight().toFloat(), Color.BLACK)
                nvg.drawCenteredTextWithShadow(Icons.GLIDE, sr.getScaledWidth() / 2f, (sr.getScaledHeight() / 2f), Color(255, 255, 255, (fadeAnimation!!.getValue() * 255).toInt()).getRGB(), 0f, 130f, Fonts.ICON_OUTLINE)
            })

            framebuffer!!.unbindFramebuffer()
            framebuffer!!.framebufferRender(sr.getScaledWidth() * scaleFactor, sr.getScaledHeight() * scaleFactor)

            GlUtils.setAlphaLimit(1f)

            mc.updateDisplay()
        }

        Shindo.Companion.getInstance().setNanoVGManager(nvg)
    }
}
