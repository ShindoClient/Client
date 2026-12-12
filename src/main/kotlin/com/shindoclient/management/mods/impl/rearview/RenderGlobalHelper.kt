package com.shindoclient.management.mods.impl.rearview

import com.shindoclient.injection.interfaces.IMixinRenderGlobal
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderGlobal


class RenderGlobalHelper {
	@JvmField var mc: Minecraft
	@JvmField var rg: RenderGlobal
	@JvmField var orig: RenderGlobal? = null
	@JvmField var fancy_graphics: Boolean? = null
	@JvmField var ambient_occlusion: Int? = null

	init {
		mc = Minecraft.getMinecraft()
		rg = RenderGlobal(mc)
		orig = null
	}

	fun getSettings() {
		fancy_graphics = mc.gameSettings.fancyGraphics
		ambient_occlusion = mc.gameSettings.ambientOcclusion
	}

	fun settingsChanged(): Boolean {
		return fancy_graphics != mc.gameSettings.fancyGraphics || ambient_occlusion != mc.gameSettings.ambientOcclusion
	}

	fun switchTo() {
		if (orig == null) orig = mc.renderGlobal
		if ((orig as IMixinRenderGlobal).`client$getWorldClient`() !== (rg as IMixinRenderGlobal).`client$getWorldClient`()) {
			rg.setWorldAndLoadRenderers((orig as IMixinRenderGlobal).`client$getWorldClient`())
			getSettings()
		} else if (settingsChanged()) {
			rg.loadRenderers()
			getSettings()
		}
		mc.renderGlobal = rg
	}

	fun switchFrom() {
		if (orig != null) {
			mc.renderGlobal = orig
		}
		orig = null
	}
}