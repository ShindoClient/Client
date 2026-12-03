package com.shindoclient.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.Tessellator
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.client.renderer.vertex.DefaultVertexFormats
import net.minecraft.util.Vec3
import com.shindoclient.injection.interfaces.IMixinMinecraft
import net.minecraft.util.AxisAlignedBB
import com.shindoclient.injection.interfaces.IMixinRenderManager
import net.minecraft.entity.Entity
import net.minecraft.util.ResourceLocation
import java.awt.Color
import java.util.ConcurrentModificationException
import kotlin.math.cos
import kotlin.math.sin

@Suppress("UNUSED")
object Render3DUtils {
    private val mc: Minecraft = Minecraft.getMinecraft()

    @JvmStatic
    fun drawFillBox(box: AxisAlignedBB) {
        GlStateManager.disableCull()
        val tessellator = Tessellator.getInstance()
        val worldrenderer = tessellator.worldRenderer

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.minX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.minZ).endVertex()
        tessellator.draw()

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.maxX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.minZ).endVertex()
        tessellator.draw()

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.minX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.maxZ).endVertex()
        tessellator.draw()

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.minX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.maxZ).endVertex()
        tessellator.draw()

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.minX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.maxY, box.minZ).endVertex()
        tessellator.draw()

        worldrenderer.begin(6, DefaultVertexFormats.POSITION)
        worldrenderer.pos(box.minX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.minZ).endVertex()
        worldrenderer.pos(box.maxX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.maxZ).endVertex()
        worldrenderer.pos(box.minX, box.minY, box.minZ).endVertex()
        tessellator.draw()

        GlStateManager.enableCull()
    }

    @JvmStatic
    fun drawBoundingBox(aa: AxisAlignedBB) {
        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        GL11.glEnd()

        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        GL11.glEnd()

        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        GL11.glEnd()

        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        GL11.glEnd()

        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        GL11.glEnd()

        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.maxZ))
        glVertex3D(getRenderPos(aa.minX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.minX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.minZ))
        glVertex3D(getRenderPos(aa.maxX, aa.maxY, aa.maxZ))
        glVertex3D(getRenderPos(aa.maxX, aa.minY, aa.maxZ))
        GL11.glEnd()
    }

    private fun glVertex3D(vector3d: Vec3) {
        GL11.glVertex3d(vector3d.xCoord, vector3d.yCoord, vector3d.zCoord)
    }

    private fun getRenderPos(x: Double, y: Double, z: Double): Vec3 {
        var x = x
        var y = y
        var z = z
        x -= (mc.renderManager as IMixinRenderManager).getRenderPosX()
        y -= (mc.renderManager as IMixinRenderManager).getRenderPosY()
        z -= (mc.renderManager as IMixinRenderManager).getRenderPosZ()

        return Vec3(x, y, z)
    }

    @JvmStatic
    fun drawTargetIndicator(entity: Entity, rad: Double, color: Color) {
        GL11.glPushMatrix()
        GL11.glDisable(3553)
        GL11.glEnable(2848)
        GL11.glEnable(2832)
        GL11.glEnable(3042)
        GL11.glBlendFunc(770, 771)
        GL11.glHint(3154, 4354)
        GL11.glHint(3155, 4354)
        GL11.glHint(3153, 4354)
        GL11.glDepthMask(false)
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.0f)
        GL11.glShadeModel(GL11.GL_SMOOTH)
        GlStateManager.disableCull()
        GL11.glBegin(GL11.GL_TRIANGLE_STRIP)

        val x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (mc as IMixinMinecraft).getTimer().renderPartialTicks - ((mc.renderManager as IMixinRenderManager?))!!.getRenderPosX()
        val y = (entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (mc as IMixinMinecraft).getTimer().renderPartialTicks - ((mc.renderManager as IMixinRenderManager?))!!.getRenderPosY()) + sin(System.currentTimeMillis() / 2E+2) + 1
        val z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (mc as IMixinMinecraft).getTimer().renderPartialTicks - ((mc.renderManager as IMixinRenderManager?))!!.getRenderPosZ()

        var c: Color

        var i = 0f
        while (i < Math.PI * 2) {
            val vecX = x + rad * cos(i.toDouble())
            val vecZ = z + rad * sin(i.toDouble())

            c = color

            GL11.glColor4f(c.red / 255f,
                c.green / 255f,
                c.blue / 255f,
                0f
            )
            GL11.glVertex3d(vecX, y - cos(System.currentTimeMillis() / 2E+2) / 2.0f, vecZ)
            GL11.glColor4f(c.red / 255f,
                c.green / 255f,
                c.blue / 255f,
                0.40f
            )
            GL11.glVertex3d(vecX, y, vecZ)
            i += (Math.PI * 2 / 64f).toFloat()
        }

        GL11.glEnd()
        GL11.glShadeModel(GL11.GL_FLAT)
        GL11.glDepthMask(true)
        GL11.glEnable(2929)
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1f)
        GlStateManager.enableCull()
        GL11.glDisable(2848)
        GL11.glDisable(2848)
        GL11.glEnable(2832)
        GL11.glEnable(3553)
        GL11.glPopMatrix()
        GL11.glColor3f(255f, 255f, 255f)
    }

    private fun drawFilledCircleNoGL(x: Int, y: Int, r: Double, c: Int, quality: Int) {
        val f = ((c shr 24) and 0xff) / 255f
        val f1 = ((c shr 16) and 0xff) / 255f
        val f2 = ((c shr 8) and 0xff) / 255f
        val f3 = (c and 0xff) / 255f

        val tessellator = Tessellator.getInstance()
        val worldrenderer = tessellator.worldRenderer

        val size = r.toFloat()

        GlStateManager.disableLighting()
        GlStateManager.enableBlend()
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
        GlStateManager.disableCull()

        GlStateManager.color(f1, f2, f3, f)
        GlStateManager.translate(x.toFloat(), y.toFloat(), 0f)

        mc.textureManager.bindTexture(ResourceLocation("shindo/circle.png"))
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX)
        worldrenderer.pos(-size.toDouble(), -size.toDouble(), 0.0).tex(0.0, 0.0).endVertex()
        worldrenderer.pos(-size.toDouble(), size.toDouble(), 0.0).tex(0.0, 1.0).endVertex()
        worldrenderer.pos(size.toDouble(), size.toDouble(), 0.0).tex(1.0, 1.0).endVertex()
        worldrenderer.pos(size.toDouble(), -size.toDouble(), 0.0).tex(1.0, 0.0).endVertex()
        tessellator.draw()

        GlStateManager.translate(-x.toFloat(), -y.toFloat(), 0f)
        GlStateManager.enableLighting()
        GlStateManager.disableBlend()
        GlStateManager.enableCull()
    }

    @JvmStatic
    fun renderBreadCrumbs(vec3s: MutableList<Vec3>, color: Color) {
        GlStateManager.disableDepth()

        var i = 0
        try {
            for (v in vec3s) {
                i++

                var draw = true

                val x = v.xCoord - (mc.renderManager as IMixinRenderManager).getRenderPosX()
                val y = v.yCoord - (mc.renderManager as IMixinRenderManager).getRenderPosY()
                val z = v.zCoord - (mc.renderManager as IMixinRenderManager).getRenderPosZ()

                val distanceFromPlayer = mc.thePlayer.getDistance(v.xCoord, v.yCoord - 1, v.zCoord)
                var quality = (distanceFromPlayer * 4 + 10).toInt()

                if (quality > 350) quality = 350

                if (i % 10 != 0 && distanceFromPlayer > 25) {
                    draw = false
                }

                if (i % 3 == 0 && distanceFromPlayer > 15) {
                    draw = false
                }

                if (draw) {
                    GL11.glPushMatrix()
                    GL11.glTranslated(x, y, z)

                    val scale = 0.04f
                    GL11.glScalef(-scale, -scale, -scale)

                    GL11.glRotated(-(mc.renderManager).playerViewY.toDouble(), 0.0, 1.0, 0.0)
                    GL11.glRotated((mc.renderManager).playerViewX.toDouble(), 1.0, 0.0, 0.0)

                    val c = color

                    drawFilledCircleNoGL(0, 0, 0.7, Color(c.red, c.green, c.blue, 100).hashCode(), quality)

                    if (distanceFromPlayer < 4) {
                        drawFilledCircleNoGL(0, 0, 1.4, Color(c.red, c.green, c.blue, 50).hashCode(), quality)
                    }

                    if (distanceFromPlayer < 20) {
                        drawFilledCircleNoGL(0, 0, 2.3, Color(c.red, c.green, c.blue, 30).hashCode(), quality)
                    }

                    GL11.glScalef(0.8f, 0.8f, 0.8f)

                    GL11.glPopMatrix()
                }
            }
        } catch (ignored: ConcurrentModificationException) {
        }

        GlStateManager.enableDepth()

        GL11.glColor3d(255.0, 255.0, 255.0)
    }
}
