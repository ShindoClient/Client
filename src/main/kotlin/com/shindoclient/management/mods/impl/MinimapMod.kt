package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.utils.render.RenderUtils
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import net.minecraft.entity.player.EntityPlayer
import com.shindoclient.utils.buffer.ScreenStencil
import com.shindoclient.management.mods.impl.minimap.ChunkAtlas
import com.shindoclient.events.impl.EventLoadWorld
import com.shindoclient.events.EventTarget
import java.awt.Color

class MinimapMod : HUDMod(Icons.MAP_24, TranslateText.MINIMAP, TranslateText.MINIMAP_DESCRIPTION, "", false) {
    private val widthSetting = NumberSetting(TranslateText.WIDTH, this, 150.0, 10.0, 180.0, true)
    private val heightSetting = NumberSetting(TranslateText.HEIGHT, this, 70.0, 10.0, 180.0, true)
    private val alphaSetting = NumberSetting(TranslateText.ALPHA, this, 1.0, 0.0, 1.0, false)

    private val stencil = ScreenStencil()
    private var chunkAtlas: ChunkAtlas? = null

    override fun setup() {
        chunkAtlas = ChunkAtlas(10)
    }

    @EventTarget fun onRenderNVG(event: EventNVG) {
        val width = widthSetting.getValueInt()
        val height = heightSetting.getValueInt()
        event.renderer().drawShadow(this.getX().toFloat(), this.getY().toFloat(), width * this.getScale(), height * this.getScale(), 6 * this.getScale())
    }

    @EventTarget fun onRender2D(event: EventRender2D) {
        val width = widthSetting.getValueInt()
        val height = heightSetting.getValueInt()

        GlStateManager.enableTexture2D()
        GlStateManager.disableBlend()

        stencil.wrap(Runnable { drawMap(event.getPartialTicks()) }, this.getX().toFloat(), this.getY()
            .toFloat(), width * this.getScale(), height * this.getScale(), 6 * this.getScale(), alphaSetting.getValueFloat())

        this.setWidth(width)
        this.setHeight(height)
    }

    private fun drawMap(partialTicks: Float) {
        val width = widthSetting.getValueInt()
        val height = heightSetting.getValueInt()
        val tessellator = Tessellator.getInstance()
        val worldRenderer = tessellator.getWorldRenderer()
        val p: EntityPlayer = mc.thePlayer

        val x = lerp(p.prevPosX, p.posX, partialTicks)
        val z = lerp(p.prevPosZ, p.posZ, partialTicks)
        val yaw = lerp(p.prevRotationYaw.toDouble(), p.rotationYaw.toDouble(), partialTicks)

        chunkAtlas!!.loadChunks(x.toInt() shr 4, z.toInt() shr 4)

        RenderUtils.drawRect(this.getX().toFloat(), this.getY().toFloat(), this.getWidth().toFloat(), this.getHeight().toFloat(), Color(138, 176, 254))

        GlUtils.startTranslate(this.getX() + (width / 2) * this.getScale(), this.getY() + (height / 2) * this.getScale())

        GL11.glRotated(180 - yaw, 0.0, 0.0, 1.0)

        GlStateManager.color(1f, 1f, 1f)
        GlStateManager.enableTexture2D()
        GlStateManager.enableAlpha()
        GlStateManager.bindTexture(chunkAtlas!!.getTextureHandle())

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)

        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX)

        val chunkWidth = chunkAtlas!!.getSpriteWidth()
        val chunkHeight = chunkAtlas!!.getSpriteHeight()

        for (sprite in chunkAtlas!!) {
            val minX = chunkAtlas!!.getSpriteX(sprite.getOffset())
            val minY = chunkAtlas!!.getSpriteY(sprite.getOffset())

            val maxX = minX + chunkWidth
            val maxY = minY + chunkHeight

            val renderX = (sprite.getChunkX() shl 4) - x
            val renderY = (sprite.getChunkZ() shl 4) - z

            worldRenderer.pos(renderX, renderY, 0.0).tex(minX, minY).endVertex()
            worldRenderer.pos(renderX, renderY + 16, 0.0).tex(minX, maxY).endVertex()
            worldRenderer.pos(renderX + 16, renderY + 16, 0.0).tex(maxX, maxY).endVertex()
            worldRenderer.pos(renderX + 16, renderY + 0, 0.0).tex(maxX, minY).endVertex()
        }

        tessellator.draw()

        GlUtils.stopTranslate()
    }

    @EventTarget fun onLoadWorld(event: EventLoadWorld?) {
        chunkAtlas!!.clear()
    }

    private fun lerp(prev: Double, current: Double, partialTicks: Float): Double {
        return prev + (current - prev) * partialTicks
    }

    override fun onEnable() {
        super.onEnable()
        chunkAtlas!!.clear()
    }
}
