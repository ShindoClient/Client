package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventPreRenderChunk
import com.shindoclient.events.impl.EventRenderChunkPosition
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.chunk.RenderChunk
import java.util.*
import kotlin.math.sin

class ChunkAnimatorMod: Mod(Lucide.SUB_GRID_24, TranslateText.CHUNK_ANIMATOR, TranslateText.CHUNK_ANIMATOR_DESCRIPTION, ModCategory.RENDER, "", false) {
	private val chunks: MutableMap<RenderChunk?, Long?> = WeakHashMap<RenderChunk?, Long?>()

	private val duration = NumberSetting(TranslateText.DURATION, this, 1.0, 0.0, 5.0, true)

	@EventTarget
	fun preRenderChunk(event: EventPreRenderChunk) {
		if (chunks.containsKey(event.renderChunk)) {
			var time: Long = chunks.get(event.renderChunk)!!
			val now = System.currentTimeMillis()

			if (time == -1L) {
				chunks.put(event.renderChunk, now)
				time = now
			}

			val passedTime = now - time

			if (passedTime < (duration.getValue() * 1000).toInt()) {
				val chunkY = event.renderChunk.position.y
				GlStateManager.translate(0f, -chunkY + this.easeOut(passedTime.toFloat(), 0f, chunkY.toFloat(), (duration.getValue() * 1000).toInt().toFloat()), 0f)
			}
		}
	}

	@EventTarget
	fun setPosition(event: EventRenderChunkPosition) {
		if (mc.thePlayer != null) {
			chunks.put(event.renderChunk, -1L)
		}
	}

	private fun easeOut(t: Float, b: Float, c: Float, d: Float): Float {
		return c * sin(t / d * (Math.PI / 2)).toFloat() + b
	}
}
