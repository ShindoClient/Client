package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.util.EnumChatFormatting
import com.shindoclient.events.impl.EventRender3D
import net.minecraft.entity.EntityLivingBase
import com.shindoclient.utils.LocationUtils
import com.shindoclient.injection.interfaces.IMixinRenderManager
import com.shindoclient.events.impl.EventTick
import com.shindoclient.events.impl.EventLoadWorld
import com.shindoclient.events.impl.EventLivingUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.utils.MathUtils
import java.util.ArrayList
import java.util.HashMap
import java.util.Random
import java.util.function.Consumer

class DamageParticlesMod : Mod(Icons.SPARKLE_24, TranslateText.DAMAGE_PARTICLES, TranslateText.DAMAGE_PARTICLES_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val healthMap = HashMap<EntityLivingBase?, Float?>()
    private val particles = ArrayList<Particle>()
    private var canRemove = false
    private var removeParticle: Particle? = null

    @EventTarget fun onTick(event: EventTick?) {
        if (canRemove) {
            particles.remove(removeParticle)
        }

        particles.forEach(Consumer { particle: Particle? ->
            particle!!.ticks++
            if (particle.ticks <= 10) {
                particle.location.setY(particle.location.getY() + particle.ticks * 0.005)
            }
            if (particle.ticks > 20) {
                canRemove = true
                removeParticle = particle
            }
        })
    }

    @EventTarget fun onLivingUpdate(event: EventLivingUpdate) {
        val entity = event.getEntity()

        if (entity === this.mc.thePlayer) {
            return
        }

        if (!healthMap.containsKey(entity)) {
            healthMap.put(entity, entity.getHealth())
        }

        val before: Float = healthMap.get(entity)!!
        val after = entity.getHealth()

        if (before != after) {
            val text: String

            if ((before - after) < 0) {
                text = EnumChatFormatting.GREEN.toString() + "" + MathUtils.roundToPlace(((before - after) * -1).toDouble(), 1)
            } else {
                text = EnumChatFormatting.YELLOW.toString() + "" + MathUtils.roundToPlace((before - after).toDouble(), 1)
            }

            val location = LocationUtils(entity)

            location.setY(entity.getEntityBoundingBox().minY
                    + ((entity.getEntityBoundingBox().maxY - entity.getEntityBoundingBox().minY) / 2))

            location.setX((location.getX() - 0.5) + (Random(System.currentTimeMillis()).nextInt(5) * 0.1))
            location.setZ((location.getZ() - 0.5) + (Random(System.currentTimeMillis() + 1).nextInt(5) * 0.1))

            particles.add(DamageParticlesMod.Particle(location, text))

            healthMap.remove(entity)
            healthMap.put(entity, entity.getHealth())
        }
    }

    @EventTarget fun onRender3D(event: EventRender3D?) {
        for (particle in this.particles) {
            val x = particle.location.getX() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosX()
            val y = particle.location.getY() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosY()
            val z = particle.location.getZ() - (mc.getRenderManager() as IMixinRenderManager).getRenderPosZ()

            GlStateManager.pushMatrix()

            GlStateManager.enablePolygonOffset()
            GlStateManager.doPolygonOffset(1.0f, -1500000.0f)

            GlStateManager.translate(x.toFloat(), y.toFloat(), z.toFloat())
            GlStateManager.rotate(-mc.getRenderManager().playerViewY, 0.0f, 1.0f, 0.0f)
            val var10001 = if (mc.gameSettings.thirdPersonView == 2) -1.0f else 1.0f
            GlStateManager.rotate(mc.getRenderManager().playerViewX, var10001, 0.0f, 0.0f)
            val scale = 0.03
            GlStateManager.scale(-scale, -scale, scale)

            GL11.glDisable(2929)
            GL11.glEnable(3042)
            GL11.glDisable(3553)
            GL11.glBlendFunc(770, 771)
            GL11.glDepthMask(true)
            GL11.glEnable(2848)
            GL11.glHint(3154, 4354)
            GL11.glHint(3155, 4354)
            GL11.glEnable(3553)
            GL11.glDisable(3042)
            GL11.glEnable(2929)
            GL11.glDisable(2848)
            GL11.glHint(3154, 4352)
            GL11.glHint(3155, 4352)

            GL11.glDepthMask(false)
            fr.drawStringWithShadow(particle.text, -(mc.fontRendererObj.getStringWidth(particle.text) / 2).toFloat(), -(mc.fontRendererObj.FONT_HEIGHT - 1).toFloat(), 0)
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f)
            GL11.glDepthMask(true)

            GlStateManager.doPolygonOffset(1.0f, 1500000.0f)
            GlStateManager.disablePolygonOffset()

            GlStateManager.popMatrix()
        }
    }

    @EventTarget fun onLoadWorld(event: EventLoadWorld?) {
        this.particles.clear()
        this.healthMap.clear()
    }

    private inner class Particle(var location: LocationUtils, var text: String?) {
        var ticks: Int = 0
    }
}
