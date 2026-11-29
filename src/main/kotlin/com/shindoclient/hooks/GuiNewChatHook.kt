package com.shindoclient.hooks

import com.shindoclient.utils.ColorUtils
import net.minecraft.client.Minecraft
import com.shindoclient.utils.render.RenderUtils
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.gui.ChatLine
import com.shindoclient.injection.interfaces.IMixinChatLine

object GuiNewChatHook {
    private val mc: Minecraft = Minecraft.getMinecraft()

    @JvmStatic fun drawStringWithHead(line: ChatLine, text: String?, x: Float, y: Float, color: Int): Int {
        var actualX = x

        val hook = line as IMixinChatLine

        val networkPlayerInfo = hook.getPlayerInfo()

        actualX += if (networkPlayerInfo != null) 10f else 0f

        if (networkPlayerInfo != null) {
            GlStateManager.enableBlend()
            GlStateManager.enableAlpha()
            GlStateManager.enableTexture2D()

            mc.getTextureManager().bindTexture(networkPlayerInfo.getLocationSkin())

            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
            GlStateManager.color(1.0f, 1.0f, 1.0f, ColorUtils.getAlphaByInt(color))

            RenderUtils.drawScaledCustomSizeModalRect(x.toDouble(), y - 0.5, 8.0f, 8.0f, 8, 8, 8.0, 8.0, 64.0f, 64.0f)
            RenderUtils.drawScaledCustomSizeModalRect(x.toDouble(), y - 0.5, 40.0f, 8.0f, 8, 8, 8.0, 8.0, 64.0f, 64.0f)

            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
        }

        return mc.fontRendererObj.drawStringWithShadow(text, actualX, y, color)
    }
}