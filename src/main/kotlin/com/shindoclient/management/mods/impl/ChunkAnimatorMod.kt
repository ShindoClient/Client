package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.chunk.RenderChunk
import com.shindoclient.events.impl.EventPreRenderChunk
import com.shindoclient.events.impl.EventRenderChunkPosition
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import java.util.WeakHashMap
import kotlin.math.sin

class ChunkAnimatorMod : Mod(Icons.SUB_GRID_24, TranslateText.CHUNK_ANIMATOR, TranslateText.CHUNK_ANIMATOR_DESCRIPTION, ModCategory.RENDER, "", false) {
    private val chunks: MutableMap<RenderChunk?, Long?> = WeakHashMap<RenderChunk?, Long?>()

    private val duration = NumberSetting(TranslateText.DURATION, this, 1.0, 0.0, 5.0, true)

    @EventTarget fun preRenderChunk(event: EventPreRenderChunk) {
        if (chunks.containsKey(event.getRenderChunk())) {
            var time: Long = chunks.get(event.getRenderChunk())!!
            val now = System.currentTimeMillis()

            if (time == -1L) {
                chunks.put(event.getRenderChunk(), now)
                time = now
            }

            val passedTime = now - time

            if (passedTime < (duration.getValue() * 1000).toInt()) {
                val chunkY = event.getRenderChunk().getPosition().getY()
                GlStateManager.translate(0f, -chunkY + this.easeOut(passedTime.toFloat(), 0f, chunkY.toFloat(), (duration.getValue() * 1000).toInt()
                    .toFloat()), 0f)
            }
        }
    }

    @EventTarget fun setPosition(event: EventRenderChunkPosition) {
        if (mc.thePlayer != null) {
            chunks.put(event.getRenderChunk(), -1L)
        }
    }

    private fun easeOut(t: Float, b: Float, c: Float, d: Float): Float {
        return c * sin(t / d * (Math.PI / 2)).toFloat() + b
    }
}
