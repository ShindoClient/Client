package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.utils.buffer.ScreenAnimation
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import net.minecraft.item.ItemStack
import net.minecraft.init.Blocks
import net.minecraft.client.renderer.RenderHelper
import net.minecraft.util.BlockPos
import net.minecraft.block.state.IBlockState
import net.minecraft.util.MovingObjectPosition.MovingObjectType
import com.shindoclient.animation.normal.Direction
import com.shindoclient.events.EventTarget
import net.minecraft.block.Block

class BlockInfoMod : HUDMod(Icons.RECEIPT_CUBE_24, TranslateText.BLOCK_INFO, TranslateText.BLOCK_INFO_DESCRIPTION, "waila", false) {
    private var lastSelection: Long = 0

    private var introAnimation: Animation? = null
    private val screenAnimation = ScreenAnimation()

    private var pos: BlockPos? = null
    private var state: IBlockState? = null
    private var block: Block? = null

    override fun setup() {
        introAnimation = EaseBackIn(320, 1.0, 2.0f)
        introAnimation!!.setDirection(Direction.BACKWARDS)
    }

    @EventTarget fun onRender2D(event: EventRender2D?) {
        screenAnimation.wrap(Runnable { this.drawBlock() }, Runnable { this.drawNanoVG() }, this.getX().toFloat(), this.getY().toFloat(), this.getWidth()
            .toFloat(), this.getHeight().toFloat(), 2 - introAnimation!!.getValueFloat(), introAnimation!!.getValueFloat())

        this.setWidth(80)
        this.setHeight(80)
    }

    private fun drawBlock() {
        if (block == null || block == Blocks.portal || block == Blocks.end_portal) {
            return
        }
        val depth = GL11.glGetBoolean(GL11.GL_DEPTH_TEST)
        GlStateManager.enableDepth()
        GlStateManager.depthMask(true)
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT)
        RenderHelper.enableGUIStandardItemLighting()
        GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getWidth().toFloat(), this.getHeight().toFloat(), 2f * this.getScale())
        mc.getRenderItem().renderItemAndEffectIntoGUI(ItemStack(block), this.getX() + (this.getWidth() / 2) - 8, this.getY() + (this.getHeight() / 2) - 8)
        GlUtils.stopScale()
        RenderHelper.disableStandardItemLighting()
        if (!depth) GlStateManager.disableDepth()
    }

    private fun drawNanoVG() {
        if ((mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectType.BLOCK) || this.isEditing()) {
            if (this.isEditing()) {
                block = Blocks.grass
            } else {
                pos = mc.objectMouseOver.getBlockPos()
                state = mc.theWorld.getBlockState(pos)
                block = state!!.getBlock()
            }

            introAnimation!!.setDirection(Direction.FORWARDS)
            lastSelection = System.currentTimeMillis()
        } else {
            if (System.currentTimeMillis() - lastSelection > 1000) {
                introAnimation!!.setDirection(Direction.BACKWARDS)
            }
        }

        if (block != null && (block != Blocks.portal) && (block != Blocks.end_portal)) {
            this.drawBackground(80f, 80f)

            this.drawCenteredText(block!!.getLocalizedName(), 40f, 10f, 9f, getHudFont(1))
        }
    }
}
