package com.shindoclient.management.mods.impl;

import java.util.Map;
import java.util.WeakHashMap;

import com.shindoclient.events.EventTarget;
import com.shindoclient.events.impl.EventPreRenderChunk;
import com.shindoclient.events.impl.EventRenderChunkPosition;
import com.shindoclient.management.language.TranslateText;
import com.shindoclient.management.mods.Mod;
import com.shindoclient.management.mods.ModCategory;
import com.shindoclient.management.mods.settings.impl.NumberSetting;
import com.shindoclient.management.nanovg.font.Icons;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.chunk.RenderChunk;

public class ChunkAnimatorMod extends Mod {

	private final Map<RenderChunk, Long> chunks = new WeakHashMap<>();
	
	private NumberSetting duration = new NumberSetting(TranslateText.DURATION, this, 1, 0, 5, true);
	
	public ChunkAnimatorMod() {
		super(Icons.SUB_GRID_24, TranslateText.CHUNK_ANIMATOR, TranslateText.CHUNK_ANIMATOR_DESCRIPTION, ModCategory.RENDER, "", false);
	}

	@EventTarget
	public void preRenderChunk(EventPreRenderChunk event) {
		if(chunks.containsKey(event.getRenderChunk())) {
			
			long time = chunks.get(event.getRenderChunk());
			long now = System.currentTimeMillis();

			if(time == -1L) {
				chunks.put(event.getRenderChunk(), now);
				time = now;
			}

			long passedTime = now - time;

			if(passedTime < (int) (duration.getValue() * 1000)) {
				int chunkY = event.getRenderChunk().getPosition().getY();
				GlStateManager.translate(0, -chunkY + this.easeOut(passedTime, 0, chunkY, (int) (duration.getValue() * 1000)), 0);
			}
		}
	}
	
	@EventTarget
	public void setPosition(EventRenderChunkPosition event) {
		if(mc.thePlayer != null) {
			chunks.put(event.getRenderChunk(), -1L);
		}
	}

	private float easeOut(float t,float b , float c, float d) {
		return c * (float)Math.sin(t/d * (Math.PI/2)) + b;	
	}
}
