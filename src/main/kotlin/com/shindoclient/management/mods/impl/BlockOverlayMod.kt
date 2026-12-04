package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventBlockHighlightRender
import com.shindoclient.management.color.AccentColor
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.ColorSetting
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.ColorUtils
import com.shindoclient.utils.Render3DUtils
import com.shindoclient.utils.TimerUtils
import net.minecraft.block.material.Material
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.client.renderer.RenderGlobal
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.inventory.IInventory
import net.minecraft.util.AxisAlignedBB
import net.minecraft.util.MovingObjectPosition
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import net.minecraft.world.WorldSettings
import org.lwjgl.opengl.GL11
import java.awt.Color

class BlockOverlayMod: Mod(Lucide.CUBE_24, TranslateText.BLOCK_OVERLAY, TranslateText.BLOCK_OVERLAY_DESCRIPTION, ModCategory.RENDER, "blockoutline", false) {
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

	@EventTarget
	fun onBlockHighlightRender(event: EventBlockHighlightRender) {
		val currentColor: AccentColor = Shindo.getInstance().getColorManager().getCurrentColor()

		event.isCancelled = true

		if (!canRender(event.objectMouseOver)) {
			return
		}

		GlStateManager.enableBlend()
		GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0)

		if (depthSetting.isToggled()) {
			GlStateManager.disableDepth()
		}

		GlStateManager.disableTexture2D()

		GlStateManager.depthMask(false)
		val blockpos = event.objectMouseOver.blockPos
		val block = mc.theWorld.getBlockState(blockpos).block

		if (block.material !== Material.air && mc.theWorld.worldBorder.contains(blockpos)) {
			block.setBlockBoundsBasedOnState(mc.theWorld, blockpos)

			val x = (mc.renderViewEntity.lastTickPosX + (mc.renderViewEntity.posX - mc.renderViewEntity.lastTickPosX) * event.partialTicks.toDouble())
			val y = (mc.renderViewEntity.lastTickPosY + (mc.renderViewEntity.posY - mc.renderViewEntity.lastTickPosY) * event.partialTicks.toDouble())
			val z = (mc.renderViewEntity.lastTickPosZ + (mc.renderViewEntity.posZ - mc.renderViewEntity.lastTickPosZ) * event.partialTicks.toDouble())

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

					val renderBB = AxisAlignedBB(simpleAnimation[0]!!.value - 0.01, simpleAnimation[1]!!.value - 0.01, simpleAnimation[2]!!.value - 0.01, simpleAnimation[3]!!.value + 0.01, simpleAnimation[4]!!.value + 0.01, simpleAnimation[5]!!.value + 0.01)

					if (fillSetting.isToggled()) {
						ColorUtils.setColor(if (customColorSetting.isToggled()) fillColorSetting.getColor().rgb else currentColor.getInterpolateColor().rgb, fillAlphaSetting.getValueFloat())
						Render3DUtils.drawFillBox(interpolateAxis(renderBB))
					}

					if (outlineSetting.isToggled()) {
						ColorUtils.setColor(if (customColorSetting.isToggled()) outlineColorSetting.getColor().rgb else currentColor.getInterpolateColor().rgb, outlineAlphaSetting.getValueFloat())
						GL11.glLineWidth(outlineWidthSetting.getValueFloat())
						RenderGlobal.drawSelectionBoundingBox(interpolateAxis(renderBB))
					}
				}
			} else {
				selectedBox = selectedBox.expand(0.0020000000949949026, 0.0020000000949949026, 0.0020000000949949026).offset(-x, -y, -z)

				if (fillSetting.isToggled()) {
					ColorUtils.setColor(if (customColorSetting.isToggled()) fillColorSetting.getColor().rgb else currentColor.getInterpolateColor().rgb, fillAlphaSetting.getValueFloat())
					Render3DUtils.drawFillBox(selectedBox)
				}

				if (outlineSetting.isToggled()) {
					ColorUtils.setColor(if (customColorSetting.isToggled()) outlineColorSetting.getColor().rgb else currentColor.getInterpolateColor().rgb, outlineAlphaSetting.getValueFloat())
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
		val entity = mc.renderViewEntity
		var result = entity is EntityPlayer && !mc.gameSettings.hideGUI

		if (result && !(entity as EntityPlayer).capabilities.allowEdit) {
			val itemstack = entity.currentEquippedItem

			if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) {
				val selectedBlock = mc.objectMouseOver.blockPos
				val block = mc.theWorld.getBlockState(selectedBlock).block

				if (mc.playerController.currentGameType == WorldSettings.GameType.SPECTATOR) {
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
		return AxisAlignedBB(bb.minX - mc.renderManager.viewerPosX, bb.minY - mc.renderManager.viewerPosY, bb.minZ - mc.renderManager.viewerPosZ, bb.maxX - mc.renderManager.viewerPosX, bb.maxY - mc.renderManager.viewerPosY, bb.maxZ - mc.renderManager.viewerPosZ)
	}
}
