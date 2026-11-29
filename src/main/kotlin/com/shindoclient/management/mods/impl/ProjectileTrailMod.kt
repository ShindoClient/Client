package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.util.Vec3
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.management.mods.impl.projectiletrail.ProjectileTrailType
import net.minecraft.entity.projectile.EntityArrow
import net.minecraft.entity.projectile.EntityFishHook
import net.minecraft.entity.projectile.EntityThrowable
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.combo.Option
import net.minecraft.entity.Entity
import java.util.ArrayList
import java.util.Random

class ProjectileTrailMod : Mod(Icons.STAR_LINE_HORIZONTAL_3_24, TranslateText.PROJECTILE_TRAIL, TranslateText.PROJECTILE_TRAIL_DESCRIPTION, ModCategory.PLAYER, "", false) {
    private var type: ProjectileTrailType? = null

    private val throwables = ArrayList<Any?>()
    private var ticks = 0

    private val mode = ComboSetting(TranslateText.TYPE, this, TranslateText.HEARTS, object : ArrayList<Option?>() {
        private val serialVersionUID = 1L

        init {
            for (t in ProjectileTrailType.entries) {
                add(Option(t.getNameTranslate()))
            }
        }
    })

    @EventTarget fun onUpdate(event: EventUpdate?) {
        type = ProjectileTrailType.Companion.getTypeByKey(mode.getOption().getNameKey())
        ticks = if (ticks >= 20) 0 else ticks + 2

        updateThrowables()
        val iterator = mc.theWorld.getLoadedEntityList().iterator()

        while (iterator.hasNext()) {
            val entity = iterator.next()

            if (entity != null && (isValidEntity(entity) || throwables.contains(entity)) && entity.getDistanceToEntity(mc.thePlayer) > 3.0f) {
                spawnParticle(type!!, entity.getPositionVector())
            }
        }
    }

    fun spawnParticle(trail: ProjectileTrailType, vector: Vec3) {
        if (trail != ProjectileTrailType.GREEN_STAR && trail != ProjectileTrailType.HEARTS || ticks % 4 == 0) {
            if (trail != ProjectileTrailType.MUSIC_NOTES || ticks % 2 == 0) {
                val translate = trail.translate
                val velocity = trail.velocity

                for (i in 0..<trail.count) {
                    val random = Random()
                    val x = random.nextFloat() * translate * 2.0f - translate
                    val y = random.nextFloat() * translate * 2.0f - translate
                    val z = random.nextFloat() * translate * 2.0f - translate
                    val xVel = random.nextFloat() * velocity * 2.0f - velocity
                    val yVel = random.nextFloat() * velocity * 2.0f - velocity
                    val zVel = random.nextFloat() * velocity * 2.0f - velocity
                    val d0 = x.toDouble() + vector.xCoord
                    val d1 = y.toDouble() + vector.yCoord
                    val d2 = z.toDouble() + vector.zCoord

                    mc.theWorld.spawnParticle(trail.particle, true, d0, d1, d2, xVel.toDouble(), yVel.toDouble(), zVel.toDouble(), *IntArray(0))
                }
            }
        }
    }

    fun isValidEntity(entity: Entity): Boolean {
        if (entity.posX == entity.prevPosX && entity.posY == entity.prevPosY && entity.posZ == entity.prevPosZ) {
            return false
        } else {
            if (entity is EntityArrow) {
                if (entity.shootingEntity != null && entity.shootingEntity == mc.thePlayer) {
                    return true
                }
            } else if (entity is EntityFishHook) {
                if (entity.angler != null && entity.angler == mc.thePlayer) {
                    return true
                }
            } else if (entity is EntityThrowable && entity.ticksExisted == 1 && entity.getDistanceSqToEntity(mc.thePlayer) <= 11.0 && !throwables.contains(entity)) {
                throwables.add(entity)
                return true
            }

            return false
        }
    }

    fun updateThrowables() {
        val iterator = throwables.iterator()

        while (iterator.hasNext()) {
            val throwable = iterator.next() as EntityThrowable?

            if (throwable == null || throwable.isDead) {
                iterator.remove()
            }
        }
    }
}
