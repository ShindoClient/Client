package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.texture.DynamicTexture
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.injection.interfaces.IMixinMinecraft
import net.minecraft.client.resources.IResourcePack
import net.minecraft.client.resources.ResourcePackRepository
import com.shindoclient.events.impl.EventSwitchTexture
import net.minecraft.client.renderer.texture.TextureUtil
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.util.ResourceLocation
import java.io.IOException
import java.lang.Exception

class PackDisplayMod : HUDMod(Icons.TEXT_BULLET_LIST_SQUARE_24, TranslateText.PACK_DISPLAY, TranslateText.PACK_DISPLAY_DESCRIPTION, "", false) {
    private var pack: IResourcePack? = null
    private var currentPack: ResourceLocation? = null
    private val resourcePackRepository: ResourcePackRepository = mc.getResourcePackRepository()
    private var packs: MutableList<ResourcePackRepository.Entry?> = resourcePackRepository.getRepositoryEntries()

    private val compactSetting = BooleanSetting(TranslateText.COMPACT, this, false)

    override fun onEnable() {
        super.onEnable()
        this.loadTexture()
    }

    @EventTarget fun onRender2D(event: EventNVG?) {
        if (pack == null) {
            pack = this.getCurrentPack()
        }

        drawNanoVG()
    }

    private fun drawNanoVG() {
        val name = ColorUtils.removeColorCode(pack!!.getPackName()).replace(".zip", "")

        val stringWidth = this.getTextWidth(name, 9f, getHudFont(1))
        val compact = compactSetting.isToggled()
        val imgSize = if (compact) 12 else 30
        val imgX = if (compact) 5f else 4.5f
        val imgY = if (compact) 3f else 4.5f
        val textX = if (compact) 20.5f else 38f
        val textY = if (compact) 5.5f else 7f

        this.drawBackground((if (compact) 24 else 44) + stringWidth, (if (compact) 18 else 39).toFloat())

        this.drawRoundedImage(mc.getTextureManager().getTexture(currentPack)
            .getGlTextureId(), imgX, imgY, imgSize.toFloat(), imgSize.toFloat(), (if (compact) 2 else 4).toFloat())
        this.drawText(name, textX, textY, 9f, getHudFont(1))

        this.setWidth(((if (compact) 24 else 44) + stringWidth).toInt())
        this.setHeight(if (compact) 18 else 39)
    }

    @EventTarget fun onSwitchTexture(event: EventSwitchTexture?) {
        packs = resourcePackRepository.getRepositoryEntries()
        pack = this.getCurrentPack()
        this.loadTexture()
    }

    private fun loadTexture() {
        var dynamicTexture: DynamicTexture?
        try {
            dynamicTexture = DynamicTexture(getCurrentPack()!!.getPackImage())
        } catch (e: Exception) {
            try {
                dynamicTexture = DynamicTexture((mc as IMixinMinecraft).getMcDefaultResourcePack().getPackImage())
            } catch (e1: IOException) {
                dynamicTexture = TextureUtil.missingTexture
            }
        }

        this.currentPack = mc.getTextureManager().getDynamicTextureLocation("texturepackicon", dynamicTexture)
    }

    private fun getCurrentPack(): IResourcePack? {
        if (packs.size > 0) {
            val last = packs.get(packs.size - 1)!!.getResourcePack()
            return last
        }
        return (mc as IMixinMinecraft).getMcDefaultResourcePack()
    }
}
