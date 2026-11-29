package com.shindoclient.management.mods.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.mods.settings.impl.ComboSetting
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.GlStateManager
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import net.minecraft.client.renderer.RenderHelper
import net.minecraft.entity.player.EntityPlayer
import com.shindoclient.events.impl.EventRenderTooltip
import com.shindoclient.events.impl.EventRenderExpBar
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.awt.Color
import java.util.ArrayList
import java.util.Arrays
import kotlin.math.max

class ModernHotbarMod : HUDMod(Icons.EXTENDED_DOCK_24, TranslateText.MODERN_HOTBAR, TranslateText.MODERN_HOTBAR_DESCRIPTION, "", false) {
    private val animation = SimpleAnimation(0.0f)

    private var barX = 0f
    private var barY = 0f
    private var barWidth = 0f
    private var barHeight = 0f
    private var selX = 0f

    private val designSetting = ComboSetting(TranslateText.DESIGN, this, TranslateText.CLIENT, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.NORMAL), Option(TranslateText.SHINDO), Option(TranslateText.CHILL), Option(TranslateText.CLIENT))))

    private val smoothSetting = BooleanSetting(TranslateText.SMOOTH, this, true)

    private val pickupAnimation = ComboSetting(TranslateText.PICKUP_ANIM, this, TranslateText.PICKUP_POP, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.PICKUP_POP), Option(TranslateText.PICKUP_BREAD), Option(TranslateText.PICKUP_VANILLA))))

    init {
        this.setDraggable(false)
    }

    @EventTarget fun onRenderNVG(event: EventNVG) {
        drawNanoVG(event.renderer())
    }

    @EventTarget fun onRender2D(event: EventRender2D) {
        val sr = ScaledResolution(mc)
        val option = designSetting.getOption()
        if (this.isEditing()) {
            return
        }

        if (mc.getRenderViewEntity() is EntityPlayer) {
            val entityplayer = mc.getRenderViewEntity() as EntityPlayer

            GlStateManager.enableRescaleNormal()
            GlStateManager.enableBlend()
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)
            RenderHelper.enableGUIStandardItemLighting()

            for (j in 0..8) {
                val k = sr.getScaledWidth() / 2 - 90 + j * 20 + 2
                var l = sr.getScaledHeight() - 16 - 3

                if (option.getTranslate() == TranslateText.CHILL) {
                    l = l + 4
                }

                renderHotBarItem(j, k, l - 4, event.getPartialTicks(), entityplayer)
            }

            RenderHelper.disableStandardItemLighting()
            GlStateManager.disableRescaleNormal()
            GlStateManager.disableBlend()
        }
    }

    private fun renderHotBarItem(index: Int, xPos: Int, yPos: Int, partialTicks: Float, entityPlayer: EntityPlayer) {
        val option = pickupAnimation.getOption()
        val itemstack = entityPlayer.inventory.mainInventory[index]
        val animTreatment = option.getTranslate() == TranslateText.PICKUP_BREAD

        if (itemstack != null) {
            val take = if (animTreatment) partialTicks / 2 else partialTicks
            val progress = itemstack.animationsToGo.toFloat() - take
            if (progress > 0.0f) {
                // from betterhotbarmod
                GlStateManager.pushMatrix()
                GlStateManager.translate((xPos + 8).toFloat(), (yPos + 12).toFloat(), 0.0f)
                if (option.getTranslate() == TranslateText.PICKUP_BREAD) {
                    val scaleAmount = 1.0f + progress / 2.5f
                    GlStateManager.scale(max(1.0f, scaleAmount / (1.0f / (scaleAmount / 2))), scaleAmount, 1.0f)
                } else if (option.getTranslate() == TranslateText.PICKUP_POP) {
                    val scaleAmount = 1.0f + progress / 5.0f
                    GlStateManager.scale(scaleAmount, scaleAmount, 1.0f)
                } else {
                    val scaleAmount = 1.0f + progress / 5.0f
                    GlStateManager.scale(1.0f / scaleAmount, (scaleAmount + 1.0f) / 2.0f, 1.0f)
                }

                GlStateManager.translate(-(xPos + 8).toFloat(), -(yPos + 12).toFloat(), 0.0f)
            }

            mc.getRenderItem().renderItemAndEffectIntoGUI(itemstack, xPos, yPos)

            if (progress > 0.0f) {
                GlStateManager.popMatrix()
            }

            mc.getRenderItem().renderItemOverlays(mc.fontRendererObj, itemstack, xPos, yPos)
        }
    }

    private fun drawNanoVG(nvg: NanoVGManager) {
        val sr = ScaledResolution(mc)
        val option = designSetting.getOption()
        val currentColor: AccentColor = Shindo.Companion.getInstance().getColorManager().getCurrentColor()
        val isText = InternalSettingsMod.Companion.getInstance().getModThemeSetting().getOption().getTranslate() == TranslateText.TEXT

        if (mc.getRenderViewEntity() is EntityPlayer) {
            if (option.getTranslate() != TranslateText.CHILL) {
                barX = sr.getScaledWidth() / 2.0f - 91
                barY = (sr.getScaledHeight() - 26).toFloat()
                barWidth = (91 * 2).toFloat()
                barHeight = 22f

                if (option.getTranslate() == TranslateText.SHINDO) {
                    nvg.drawShadow(barX, barY, barWidth, barHeight, 6f)
                    nvg.drawGradientRoundedRect(barX, barY, barWidth, barHeight, 6f, ColorUtils.applyAlpha(currentColor.getColor1(), 190), ColorUtils.applyAlpha(currentColor.getColor2(), 190))
                } else if (option.getTranslate() == TranslateText.CLIENT) {
                    if (isText) {
                        nvg.drawShadow(barX, barY, barWidth, barHeight, 6f)
                    }
                    this.setScale(1f)
                    this.setX(barX.toInt())
                    this.setY(barY.toInt())
                    drawBackground(barWidth, barHeight, 6f)
                } else {
                    nvg.drawShadow(barX, barY, barWidth, barHeight, 6f)
                    nvg.drawRoundedRect(barX, barY, barWidth, barHeight, 6f, Color(0, 0, 0, 100))
                }
            } else {
                barX = 0f
                barY = (sr.getScaledHeight() - 22).toFloat()
                barWidth = sr.getScaledWidth().toFloat()
                barHeight = 22f

                nvg.drawShadow(barX, barY, barWidth, barHeight, 0f)
                nvg.drawRect(barX, barY, barWidth, barHeight, Color(20, 20, 20, 180))
            }

            val entityplayer = mc.getRenderViewEntity() as EntityPlayer

            val i = sr.getScaledWidth() / 2

            if (smoothSetting.isToggled()) {
                animation.setAnimation((i - 91 - 1 + entityplayer.inventory.currentItem * 20).toFloat(), 18.0)
                selX = animation.getValue()
            } else {
                selX = (i - 91 - 1 + entityplayer.inventory.currentItem * 20).toFloat()
            }

            if (option.getTranslate() != TranslateText.CHILL) {
                if (option.getTranslate() == TranslateText.SHINDO) {
                    nvg.drawRoundedRect(selX + 1, (sr.getScaledHeight() - 22 - 4).toFloat(), 22f, 22f, 6f, Color(255, 255, 255, 140))
                } else {
                    nvg.drawRoundedRect(selX + 1, (sr.getScaledHeight() - 22 - 4).toFloat(), 22f, 22f, 6f, Color(0, 0, 0, 100))
                }
            } else {
                nvg.drawRect(selX + 1, (sr.getScaledHeight() - 22).toFloat(), 22f, 22f, Color(230, 230, 230, 180))
            }
        }
    }

    @EventTarget fun onRenderTooltip(event: EventRenderTooltip) {
        event.setCancelled(true)
    }

    @EventTarget fun onRenderExpBar(event: EventRenderExpBar) {
        val option = designSetting.getOption()

        event.setCancelled(option.getTranslate() != TranslateText.CHILL)
    }
}
