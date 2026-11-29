package com.shindoclient.utils.render

import com.shindoclient.Shindo
import net.minecraft.client.Minecraft
import com.shindoclient.events.impl.EventRender3D
import net.minecraft.client.renderer.entity.RenderManager
import com.shindoclient.events.EventTarget
import com.shindoclient.types.Rect
import com.shindoclient.utils.proj.Projection
import net.minecraft.entity.Entity
import java.util.HashMap
import kotlin.math.max
import kotlin.math.min

class EntityProjection {
    val positionMap: MutableMap<Entity?, Rect?> = HashMap<Entity?, Rect?>()

    init {
        instance = this
        Shindo.getInstance().getEventManager().register(this)
    }

    @EventTarget private fun onRender3D(event: EventRender3D) {
        if (mc.theWorld == null || mc.thePlayer == null) return

        positionMap.clear()

        val renderManager: RenderManager = mc.renderManager
        val viewerX = renderManager.viewerPosX
        val viewerY = renderManager.viewerPosY
        val viewerZ = renderManager.viewerPosZ
        val partialTicks = event.partialTicks

        val screenWidth = Projection.VIEWPORT.get(2).toFloat()
        val screenHeight = Projection.VIEWPORT.get(3).toFloat()

        for (entity in mc.theWorld.loadedEntityList) {
            if (entity == null || entity === mc.thePlayer) continue

            //            if (!shouldRender(entity)) continue;
            val x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - viewerX
            val y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - viewerY
            val z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - viewerZ

            val halfWidth = entity.width / 2.0
            val height = entity.height.toDouble()

            var minX = Float.MAX_VALUE
            var minY = Float.MAX_VALUE
            var maxX = -Float.MAX_VALUE
            var maxY = -Float.MAX_VALUE
            var visible = false

            for (i in 0..7) {
                val cornerX = if ((i and 1) == 0) x - halfWidth else x + halfWidth
                val cornerY = if ((i and 2) == 0) y else y + height
                val cornerZ = if ((i and 4) == 0) z - halfWidth else z + halfWidth

                val screenPos = Projection.w2s(cornerX.toFloat(), cornerY.toFloat(), cornerZ.toFloat())

                if (screenPos != null && screenPos.zCoord > 0) {
                    visible = true
                    minX = min(minX.toDouble(), screenPos.xCoord).toFloat()
                    minY = min(minY.toDouble(), screenPos.yCoord).toFloat()
                    maxX = max(maxX.toDouble(), screenPos.xCoord).toFloat()
                    maxY = max(maxY.toDouble(), screenPos.yCoord).toFloat()
                }
            }

            if (visible) {
                minX = max(0f, minX)
                minY = max(0f, minY)
                maxX = min(mc.displayWidth.toFloat(), maxX)
                maxY = min(mc.displayHeight.toFloat(), maxY)

                positionMap[entity] = Rect(minX, minY, maxX - minX, maxY - minY)
            }
        }
    }

    fun getScreenPosition(entity: Entity?): Rect {
        return positionMap.get(entity)!!
    }

    companion object {
        private var instance: EntityProjection? = null

        private val mc: Minecraft = Minecraft.getMinecraft()
        private const val SMOOTHING_FACTOR = 0.85f

        @JvmStatic
        fun getInstance(): EntityProjection {
            if (instance == null) {
                instance = EntityProjection()
            }
            return instance!!
        }
    }
}
