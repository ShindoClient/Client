package com.shindoclient.management.mods.impl

import com.shindoclient.utils.TimerUtils
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import net.minecraft.world.WorldSettings
import net.minecraft.util.AxisAlignedBB
import com.shindoclient.utils.Render3DUtils
import net.minecraft.client.renderer.RenderGlobal
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import com.shindoclient.events.impl.EventBlockHighlightRender
import net.minecraft.block.material.Material
import net.minecraft.util.MovingObjectPosition
import net.minecraft.inventory.IInventory
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.awt.Color

class BlockOverlayMod : Mod(Icons.CUBE_24, TranslateText.BLOCK_OVERLAY, TranslateText.BLOCK_OVERLAY_DESCRIPTION, ModCategory.RENDER, "blockoutline", false) {
    protected var currentBB: AxisAlignedBB? = null
    protected var slideBB: AxisAlignedBB? = null
    protected var timer: TimerUtils = TimerUtils()

    private val simpleAnimation = arrayOf<SimpleAnimation?>(SimpleAnimation(0.0f), SimpleAnimation(0.0f), SimpleAnimation(0.0f), SimpleAnimation(0.0f), SimpleAnimation(0.0f), SimpleAnimation(0.0f))

    private val animationSetting = BooleanSetting(TranslateText.ANIMATION, this, false)
    private val fillSetting = BooleanSetting(TranslateText.FILL, this, true)
    private val outlineSetting = BooleanSetting(TranslateText.OUTLINE, this, true)

    private val fillAlphaSetting = NumberSetting(TranslateText.FILL_ALPHA, this, 0.15, 0.0, 1.0, false)
    private val outlineAlphaSetting = NumberSetting(TranslateText.OUTLINE_ALPHA, this, 0.15, 0.0, 1.0, false)

    private val outlineWidthSetting = NumberSetting(TranslateText.OUTLINE_WIDTH, this, 4.0, 1.0, 10.0, false)

    private val depthSetting = BooleanSetting(TranslateText.DEPTH, this, false)
    private val customColorSetting = BooleanSetting(TranslateText.CUSTOM_COLOR, this, false)
    private val fillColorSetting = ColorSetting(TranslateText.FILL_COLOR, this, Color.RED, false)
    private val outlineColorSetting = ColorSetting(TranslateText.OUTLINE_COLOR, this, Color.RED, false)

    @EventTarget fun onBlockHighlightRender(event: EventBlockHighlightRender) {
        val currentColor: AccentColor = Shindo.Companion.getInstance().getColorManager().getCurrentColor()

        event.setCancelled(true)

        if (!canRender(event.getObjectMouseOver())) {
            return
        }

        GlStateManager.enableBlend()
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)

        if (depthSetting.isToggled()) {
            GlStateManager.disableDepth()
        }

        GlStateManager.disableTexture2D()

        GlStateManager.depthMask(false)
        val blockpos = event.getObjectMouseOver().getBlockPos()
        val block = mc.theWorld.getBlockState(blockpos).getBlock()

        if (block.getMaterial() !== Material.air && mc.theWorld.getWorldBorder().contains(blockpos)) {
            block.setBlockBoundsBasedOnState(mc.theWorld, blockpos)

            val x = (mc.getRenderViewEntity().lastTickPosX
                    + (mc.getRenderViewEntity().posX - mc.getRenderViewEntity().lastTickPosX) * event.getPartialTicks().toDouble())
            val y = (mc.getRenderViewEntity().lastTickPosY
                    + (mc.getRenderViewEntity().posY - mc.getRenderViewEntity().lastTickPosY) * event.getPartialTicks().toDouble())
            val z = (mc.getRenderViewEntity().lastTickPosZ
                    + (mc.getRenderViewEntity().posZ - mc.getRenderViewEntity().lastTickPosZ) * event.getPartialTicks().toDouble())

            var selectedBox = block.getSelectedBoundingBox(mc.theWorld, blockpos)

            if (animationSetting.isToggled()) {
                if (selectedBox != currentBB) {
                    slideBB = currentBB
                    currentBB = selectedBox
                }

                val slide: AxisAlignedBB?

                if ((slideBB.also { slide = it }) != null) {
                    simpleAnimation[0]!!.setAnimation((slide!!.minX + (selectedBox.minX - slide.minX)).toFloat(), 24.0)
                    simpleAnimation[1]!!.setAnimation((slide.minY + (selectedBox.minY - slide.minY)).toFloat(), 24.0)
                    simpleAnimation[2]!!.setAnimation((slide.minZ + (selectedBox.minZ - slide.minZ)).toFloat(), 24.0)
                    simpleAnimation[3]!!.setAnimation((slide.maxX + (selectedBox.maxX - slide.maxX)).toFloat(), 24.0)
                    simpleAnimation[4]!!.setAnimation((slide.maxY + (selectedBox.maxY - slide.maxY)).toFloat(), 24.0)
                    simpleAnimation[5]!!.setAnimation((slide.maxZ + (selectedBox.maxZ - slide.maxZ)).toFloat(), 24.0)

                    val renderBB = AxisAlignedBB(
                        simpleAnimation[0]!!.getValue() - 0.01,
                        simpleAnimation[1]!!.getValue() - 0.01,
                        simpleAnimation[2]!!.getValue() - 0.01,
                        simpleAnimation[3]!!.getValue() + 0.01,
                        simpleAnimation[4]!!.getValue() + 0.01,
                        simpleAnimation[5]!!.getValue() + 0.01
                    )

                    if (fillSetting.isToggled()) {
                        ColorUtils.setColor(if (customColorSetting.isToggled()) fillColorSetting.getColor().getRGB() else currentColor.getInterpolateColor()
                            .getRGB(), fillAlphaSetting.getValueFloat())
                        Render3DUtils.drawFillBox(interpolateAxis(renderBB))
                    }

                    if (outlineSetting.isToggled()) {
                        ColorUtils.setColor(if (customColorSetting.isToggled()) outlineColorSetting.getColor().getRGB() else currentColor.getInterpolateColor()
                            .getRGB(), outlineAlphaSetting.getValueFloat())
                        GL11.glLineWidth(outlineWidthSetting.getValueFloat())
                        RenderGlobal.drawSelectionBoundingBox(interpolateAxis(renderBB))
                    }
                }
            } else {
                selectedBox = selectedBox.expand(0.0020000000949949026, 0.0020000000949949026, 0.0020000000949949026).offset(-x, -y, -z)

                if (fillSetting.isToggled()) {
                    ColorUtils.setColor(if (customColorSetting.isToggled()) fillColorSetting.getColor().getRGB() else currentColor.getInterpolateColor()
                        .getRGB(), fillAlphaSetting.getValueFloat())
                    Render3DUtils.drawFillBox(selectedBox)
                }

                if (outlineSetting.isToggled()) {
                    ColorUtils.setColor(if (customColorSetting.isToggled()) outlineColorSetting.getColor().getRGB() else currentColor.getInterpolateColor()
                        .getRGB(), outlineAlphaSetting.getValueFloat())
                    GL11.glLineWidth(outlineWidthSetting.getValueFloat())
                    RenderGlobal.drawSelectionBoundingBox(selectedBox)
                }
            }
        }

        GlStateManager.depthMask(true)
        GlStateManager.enableTexture2D()

        GlStateManager.disableBlend()

        if (depthSetting.isToggled()) {
            GlStateManager.enableDepth()
        }

        GL11.glLineWidth(2f)
    }

    private fun canRender(movingObjectPositionIn: MovingObjectPosition): Boolean {
        val entity = mc.getRenderViewEntity()
        var result = entity is EntityPlayer && !mc.gameSettings.hideGUI

        if (result && !(entity as EntityPlayer).capabilities.allowEdit) {
            val itemstack = entity.getCurrentEquippedItem()

            if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) {
                val selectedBlock = mc.objectMouseOver.getBlockPos()
                val block = mc.theWorld.getBlockState(selectedBlock).getBlock()

                if (mc.playerController.getCurrentGameType() == WorldSettings.GameType.SPECTATOR) {
                    result = block.hasTileEntity() && mc.theWorld.getTileEntity(selectedBlock) is IInventory
                } else {
                    result = itemstack != null && (itemstack.canDestroy(block) || itemstack.canPlaceOn(block))
                }
            }
        }

        result = result && movingObjectPositionIn.typeOfHit == MovingObjectType.BLOCK

        return result
    }

    fun interpolateAxis(bb: AxisAlignedBB): AxisAlignedBB {
        return AxisAlignedBB(
            bb.minX - mc.getRenderManager().viewerPosX,
            bb.minY - mc.getRenderManager().viewerPosY,
            bb.minZ - mc.getRenderManager().viewerPosZ,
            bb.maxX - mc.getRenderManager().viewerPosX,
            bb.maxY - mc.getRenderManager().viewerPosY,
            bb.maxZ - mc.getRenderManager().viewerPosZ)
    }
}
