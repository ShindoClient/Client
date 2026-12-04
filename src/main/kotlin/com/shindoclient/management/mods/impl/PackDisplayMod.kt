package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventSwitchTexture
import com.shindoclient.injection.interfaces.IMixinMinecraft
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.client.renderer.texture.TextureUtil
import net.minecraft.client.resources.IResourcePack
import net.minecraft.client.resources.ResourcePackRepository
import net.minecraft.util.ResourceLocation
import java.io.IOException

class PackDisplayMod: HUDMod(Lucide.TEXT_BULLET_LIST_SQUARE_24, TranslateText.PACK_DISPLAY, TranslateText.PACK_DISPLAY_DESCRIPTION, "", false) {
	private var pack: IResourcePack? = null
	private var currentPack: ResourceLocation? = null
	private val resourcePackRepository: ResourcePackRepository = mc.resourcePackRepository
	private var packs: MutableList<ResourcePackRepository.Entry?> = resourcePackRepository.repositoryEntries

	private val compactSetting = BooleanSetting(TranslateText.COMPACT, this, false)

	override fun onEnable() {
		super.onEnable()
		this.loadTexture()
	}

	@EventTarget
	fun onRender2D(event: EventNVG?) {
		if (pack == null) {
			pack = this.getCurrentPack()
		}

		drawNanoVG()
	}

	private fun drawNanoVG() {
		val name = ColorUtils.removeColorCode(pack!!.packName).replace(".zip", "")

		val stringWidth = this.getTextWidth(name, 9f, getHudFont(1))
		val compact = compactSetting.isToggled()
		val imgSize = if (compact) 12 else 30
		val imgX = if (compact) 5f else 4.5f
		val imgY = if (compact) 3f else 4.5f
		val textX = if (compact) 20.5f else 38f
		val textY = if (compact) 5.5f else 7f

		this.drawBackground((if (compact) 24 else 44) + stringWidth, (if (compact) 18 else 39).toFloat())

		this.drawRoundedImage(mc.textureManager.getTexture(currentPack).glTextureId, imgX, imgY, imgSize.toFloat(), imgSize.toFloat(), (if (compact) 2 else 4).toFloat())
		this.drawText(name, textX, textY, 9f, getHudFont(1))

		this.setWidth(((if (compact) 24 else 44) + stringWidth).toInt())
		this.setHeight(if (compact) 18 else 39)
	}

	@EventTarget
	fun onSwitchTexture(event: EventSwitchTexture?) {
		packs = resourcePackRepository.repositoryEntries
		pack = this.getCurrentPack()
		this.loadTexture()
	}

	private fun loadTexture() {
		var dynamicTexture: DynamicTexture?
		try {
			dynamicTexture = DynamicTexture(getCurrentPack()!!.packImage)
		} catch (e: Exception) {
			try {
				dynamicTexture = DynamicTexture((mc as IMixinMinecraft).getMcDefaultResourcePack().packImage)
			} catch (e1: IOException) {
				dynamicTexture = TextureUtil.missingTexture
			}
		}

		this.currentPack = mc.textureManager.getDynamicTextureLocation("texturepackicon", dynamicTexture)
	}

	private fun getCurrentPack(): IResourcePack? {
		if (packs.size > 0) {
			val last = packs.get(packs.size - 1)!!.resourcePack
			return last
		}
		return (mc as IMixinMinecraft).getMcDefaultResourcePack()
	}
}
