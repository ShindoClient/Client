package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.color.AccentColor
import net.minecraft.client.Minecraft
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.util.Vec3
import com.shindoclient.injection.interfaces.IMixinMinecraft
import com.shindoclient.events.impl.EventRender3D
import com.shindoclient.injection.interfaces.IMixinRenderManager
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.impl.EventJump
import kotlin.math.pow
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import java.util.ArrayList
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class JumpCircleMod : Mod(Icons.COMPONENT_2_DOUBLE_TAP_SWIPE_UP_24, TranslateText.JUMP_CIRCLE, TranslateText.JUMP_CIRCLE_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val circles: MutableList<JumpCircle> = ArrayList<JumpCircle>()
    private var jumping = false

    @EventTarget fun onUpdate(event: EventUpdate?) {
        if (jumping && mc.thePlayer.onGround) {
            jumping = false
            circles.add(JumpCircle(mc.thePlayer.getPositionVector()))
        }

        circles.removeIf { obj: JumpCircle? -> obj!!.update() }
    }

    @EventTarget fun onJump(event: EventJump?) {
        jumping = true
    }

    @EventTarget fun onRender3D(event: EventRender3D?) {
        val currentColor: AccentColor = Shindo.Companion.getInstance().getColorManager().getCurrentColor()

        GL11.glPushMatrix()
        GL11.glEnable(3042)
        GL11.glDisable(3008)
        GL11.glDisable(2884)
        GL11.glDisable(3553)
        GL11.glShadeModel(7425)

        for (circle in circles) {
            GL11.glBegin(8)
            var i = 0
            while (i <= 360) {
                val red = (currentColor.getInterpolateColor().getRGB() shr 16 and 255).toFloat() / 255.0f
                val green = (currentColor.getInterpolateColor().getRGB() shr 8 and 255).toFloat() / 255.0f
                val blue = (currentColor.getInterpolateColor().getRGB() and 255).toFloat() / 255.0f

                val pos = circle.pos()
                val x: Double = cos(Math.toRadians(i.toDouble())) * createAnimation(1.0 - circle.getAnimation((mc as IMixinMinecraft).getTimer().renderPartialTicks)) * 0.7
                val z: Double = sin(Math.toRadians(i.toDouble())) * createAnimation(1.0 - circle.getAnimation((mc as IMixinMinecraft).getTimer().renderPartialTicks)) * 0.7
                GL11.glColor4d(red.toDouble(), green.toDouble(), blue.toDouble(), 0.6 * circle.getAnimation((mc as IMixinMinecraft).getTimer().renderPartialTicks))
                GL11.glVertex3d(pos.xCoord + x, pos.yCoord + 0.2, pos.zCoord + z)
                GL11.glColor4d(red.toDouble(), green.toDouble(), blue.toDouble(), 0.2 * circle.getAnimation((mc as IMixinMinecraft).getTimer().renderPartialTicks))
                GL11.glVertex3d(pos.xCoord + x * 1.4, pos.yCoord + 0.2, pos.zCoord + z * 1.4)
                i += 5
            }
            GL11.glEnd()
        }

        GL11.glEnable(3553)
        GL11.glDisable(3042)
        GL11.glEnable(3008)
        GL11.glShadeModel(7424)
        GL11.glEnable(2884)
        GL11.glPopMatrix()
        GlStateManager.resetColor()
    }

    private inner class JumpCircle(private val vector: Vec3) {
        private val mc: Minecraft = Minecraft.getMinecraft()

        private var tick = 20
        private var prevTick = 20

        init {
            this.prevTick = this.tick
        }

        fun getAnimation(pt: Float): Double {
            return ((this.prevTick.toFloat() + (this.tick - this.prevTick).toFloat() * pt) / 20.0f).toDouble()
        }

        fun update(): Boolean {
            this.prevTick = this.tick
            return this.tick-- <= 0
        }

        fun pos(): Vec3 {
            return Vec3(this.vector.xCoord - (mc.getRenderManager() as IMixinRenderManager).getRenderPosX(), this.vector.yCoord - (mc.getRenderManager() as IMixinRenderManager).getRenderPosY(), this.vector.zCoord - (mc.getRenderManager() as IMixinRenderManager).getRenderPosZ())
        }
    }

    companion object {
        private fun createAnimation(value: Double): Double {
            return sqrt(1.0 - (value - 1.0).pow(2.0))
        }
    }
}