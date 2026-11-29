package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import org.lwjgl.opengl.GL11
import com.shindoclient.events.impl.EventRender3D
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.player.EntityPlayer
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.entity.Entity
import kotlin.math.cos
import kotlin.math.sin

class ReachCirclesMod : Mod(Icons.PHOTO_FILTER_24, TranslateText.REACH_CIRCLES, TranslateText.REACH_CIRCLES_DESCRIPTION, ModCategory.PLAYER, "", false) {
    private val lineWidthSetting = NumberSetting(TranslateText.LINE_WIDTH, this, 2.0, 1.0, 5.0, true)

    @EventTarget fun onRender3D(event: EventRender3D) {
        GL11.glPushMatrix()
        GL11.glDisable(3553)
        GL11.glEnable(3042)
        GL11.glBlendFunc(770, 771)
        GL11.glDisable(2929)
        GL11.glEnable(2848)
        GL11.glDepthMask(false)
        val iterator = mc.theWorld.loadedEntityList.iterator()

        while (iterator.hasNext()) {
            val o: Any? = iterator.next()
            val entity = o as Entity?

            if (entity is EntityLivingBase && !entity.isInvisible() && !entity.isSneaking() && entity !== mc.thePlayer && entity.canEntityBeSeen(mc.thePlayer) && !entity.isInvisible() && entity is EntityPlayer) {
                val posX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.getPartialTicks().toDouble() - mc.getRenderManager().viewerPosX
                val posY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.getPartialTicks().toDouble() - mc.getRenderManager().viewerPosY
                val posZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.getPartialTicks().toDouble() - mc.getRenderManager().viewerPosZ

                this.circle(posX, posY, posZ, if (mc.playerController.isInCreativeMode()) 4.7 else 3.4)
            }
        }

        GL11.glDepthMask(true)
        GL11.glDisable(2848)
        GL11.glEnable(2929)
        GL11.glDisable(3042)
        GL11.glEnable(3553)
        GL11.glPopMatrix()
    }

    private fun circle(x: Double, y: Double, z: Double, rad: Double) {
        val currentColor: AccentColor = Shindo.Companion.getInstance().getColorManager().getCurrentColor()

        GL11.glPushMatrix()
        val color = ColorUtils.applyAlpha(currentColor.getInterpolateColor(), 120)

        GL11.glLineWidth(lineWidthSetting.getValueFloat())
        ColorUtils.setColor(color.getRGB())
        GL11.glBegin(1)

        for (i in 0..90) {
            ColorUtils.setColor(color.getRGB(), 0.4f)
            GL11.glVertex3d(x + rad * cos(i.toDouble() * 6.283185307179586 / 45.0), y, z + rad * sin(i.toDouble() * 6.283185307179586 / 45.0))
        }

        GL11.glEnd()
        GL11.glPopMatrix()
    }
}
