package com.shindoclient.hooks

import net.minecraft.util.MathHelper
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.entity.item.EntityItem
import net.minecraft.client.resources.model.IBakedModel
import net.minecraft.item.ItemStack
import com.shindoclient.management.mods.impl.ItemPhysicsMod
import net.minecraft.client.renderer.block.model.ItemCameraTransforms
import com.shindoclient.management.mods.impl.Items2DMod
import com.shindoclient.management.mods.impl.UHCOverlayMod
import net.minecraft.init.Blocks
import net.minecraft.client.renderer.entity.RenderItem
import net.minecraft.client.renderer.texture.TextureMap
import net.minecraft.client.renderer.RenderHelper
import net.minecraft.block.Block
import net.minecraft.init.Items

object RenderEntityItemHook {
    @JvmStatic fun func_177077_a(
        itemIn: EntityItem,
        p_177077_2_: Double,
        p_177077_4_: Double,
        p_177077_6_: Double,
        p_177077_8_: Float,
        p_177077_9_: IBakedModel,
        func_177078_a: Int
    ): Int {
        val itemstack = itemIn.getEntityItem()
        val item = itemstack.getItem()
        val block = Block.getBlockFromItem(item)

        val mod: ItemPhysicsMod = ItemPhysicsMod.Companion.getInstance()
        val speed = mod.getSpeedSetting().getValueFloat()

        if (item == null) {
            return 0
        } else {
            val flag = p_177077_9_.isGui3d()
            val i = func_177078_a

            if (mod.isToggled()) {
                if (block != null) {
                    GlStateManager.translate(p_177077_2_.toFloat(), p_177077_4_.toFloat() + 0.15f, p_177077_6_.toFloat())
                } else {
                    GlStateManager.translate(p_177077_2_.toFloat(), p_177077_4_.toFloat() + 0.02f, p_177077_6_.toFloat())
                    GlStateManager.rotate(-90f, 1f, 0f, 0f)
                }
            } else {
                val f1 = MathHelper.sin((itemIn.getAge().toFloat() + p_177077_8_) / 10.0f + itemIn.hoverStart) * 0.1f + 0.1f
                val f2 = p_177077_9_.getItemCameraTransforms().getTransform(ItemCameraTransforms.TransformType.GROUND).scale.y

                GlStateManager.translate(p_177077_2_.toFloat(), p_177077_4_.toFloat() + f1 + 0.25f * f2, p_177077_6_.toFloat())
            }

            if (!mod.isToggled()) {
                if (flag || Minecraft.getMinecraft().getRenderManager().options != null) {
                    if (p_177077_9_.isGui3d() || !Items2DMod.Companion.getInstance().isToggled()) {
                        val f3 = ((itemIn.getAge().toFloat() + p_177077_8_) / 20.0f + itemIn.hoverStart) * (180f / Math.PI.toFloat())
                        GlStateManager.rotate(f3, 0.0f, 1.0f, 0.0f)
                    } else {
                        GlStateManager.rotate(180.0f - (Minecraft.getMinecraft().getRenderManager()).playerViewY, 0.0f, 1.0f, 0.0f)
                        GlStateManager.rotate(if ((Minecraft.getMinecraft()).gameSettings.thirdPersonView == 2) (Minecraft.getMinecraft()
                            .getRenderManager()).playerViewX else -(Minecraft.getMinecraft().getRenderManager()).playerViewX, 1.0f, 0.0f, 0.0f)
                    }
                }
            }

            if (!flag) {
                val f6 = -0.0f * (i - 1).toFloat() * 0.5f
                val f4 = -0.0f * (i - 1).toFloat() * 0.5f
                val f5 = -0.046875f * (i - 1).toFloat() * 0.5f
                GlStateManager.translate(f6, f4, f5)
            }

            if (mod.isToggled() && !itemIn.onGround) {
                val angle = System.currentTimeMillis() % (360 * 20) / (4.5 - (speed)).toFloat()
                GlStateManager.rotate(angle, 1f, 1f, 1f)
            }

            val uhcMod: UHCOverlayMod = UHCOverlayMod.Companion.getInstance()
            val ingotScale = uhcMod.getGoldIngotScaleSetting().getValueFloat()
            val nuggetScale = uhcMod.getGoldNuggetScaleSetting().getValueFloat()
            val appleScale = uhcMod.getGoldAppleScaleSetting().getValueFloat()
            val oreScale = uhcMod.getGoldOreScaleSetting().getValueFloat()
            val skullScale = uhcMod.getSkullScaleSetting().getValueFloat()

            val f6 = -0.0f * (i - 1).toFloat() * 0.5f
            val f4 = -0.0f * (i - 1).toFloat() * 0.5f
            val f5 = -0.046875f * (i - 1).toFloat() * 0.5f

            if (uhcMod.isToggled()) {
                if (item === Items.gold_ingot) {
                    if (!mod.isToggled()) {
                        GlStateManager.translate(f6, f4 + (ingotScale / 8), f5)
                    }

                    GlStateManager.scale(ingotScale, ingotScale, ingotScale)
                }
                if (item === Items.gold_nugget) {
                    if (!mod.isToggled()) {
                        GlStateManager.translate(f6, f4 + (nuggetScale / 8), f5)
                    }
                    GlStateManager.scale(nuggetScale, nuggetScale, nuggetScale)
                }
                if (item === Items.golden_apple) {
                    if (!mod.isToggled()) {
                        GlStateManager.translate(f6, f4 + (appleScale / 8), f5)
                    }
                    GlStateManager.scale(appleScale, appleScale, appleScale)
                }
                if (block === Blocks.gold_ore) {
                    if (!mod.isToggled()) {
                        GlStateManager.translate(f6, f4 + (oreScale / 8), f5)
                    }
                    GlStateManager.scale(oreScale, oreScale, oreScale)
                }
                if (item === Items.skull) {
                    if (!mod.isToggled()) {
                        GlStateManager.translate(f6, f4 + (skullScale / 8), f5)
                    }
                    GlStateManager.scale(skullScale, skullScale, skullScale)
                }
            }

            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
            return i
        }
    }

    @JvmStatic fun oldItemRender(instance: RenderItem, model: IBakedModel?, stack: ItemStack?) {
        GlStateManager.pushMatrix()
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture)
        Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false)
        RenderHelper.disableStandardItemLighting()
        GlStateManager.enableRescaleNormal()
        GlStateManager.enableBlend()
        GlStateManager.disableCull()
        GlStateManager.enableAlpha()
        GlStateManager.alphaFunc(516, 0.1f)
        GlStateManager.blendFunc(770, 771)
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f)
        instance.renderItem(stack, model)
        GlStateManager.disableRescaleNormal()
        GlStateManager.disableLighting()
        RenderHelper.enableStandardItemLighting()
        GlStateManager.popMatrix()
        Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture)
        Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap()
    }
}
