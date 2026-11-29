package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.GlStateManager
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import net.minecraft.item.ItemStack
import net.minecraft.client.renderer.RenderHelper
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import net.minecraft.init.Items
import java.util.ArrayList
import java.util.Arrays
import kotlin.math.abs

class ArmorStatusMod : HUDMod(Icons.SHIELD_24, TranslateText.ARMOR_STATUS, TranslateText.ARMOR_STATUS_DESCRIPTION, "", false) {
    private val modeSetting = ComboSetting(TranslateText.MODE, this, TranslateText.HORIZONTAL, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.VERTICAL), Option(TranslateText.HORIZONTAL))))
    private val valueSetting = BooleanSetting(TranslateText.VALUE, this, false)

    @EventTarget fun onRender2D(event: EventRender2D?) {
        val vertical = modeSetting.getOption().getTranslate() == TranslateText.VERTICAL

        val fakeStack = arrayOfNulls<ItemStack>(4)

        fakeStack[3] = ItemStack(Items.diamond_helmet)
        fakeStack[2] = ItemStack(Items.diamond_chestplate)
        fakeStack[1] = ItemStack(Items.diamond_leggings)
        fakeStack[0] = ItemStack(Items.diamond_boots)

        GlUtils.startScale(this.getX().toFloat(), this.getY().toFloat(), this.getScale())
        this.renderItems(if (this.isEditing()) fakeStack else mc.thePlayer.inventory.armorInventory, vertical)
        GlUtils.stopScale()

        this.setWidth(if (vertical) 16 else 16 * 4)
        this.setHeight(if (vertical) 16 * 4 else 16)
    }

    private fun renderItems(items: Array<ItemStack?>, vertical: Boolean) {
        for (i in 0..3) {
            val item = items[abs(3 - i)]
            val addX = if (vertical) 0 else 16 * i
            val addY = if (vertical) 16 * i else 0

            if (item != null) {
                this.drawItemStack(item, this.getX() + addX, this.getY() + addY)
            }
        }
    }

    private fun drawItemStack(stack: ItemStack, x: Int, y: Int) {
        GlStateManager.pushMatrix()
        RenderHelper.enableGUIStandardItemLighting()
        val itemRender = mc.getRenderItem()

        GlStateManager.translate(0f, 0f, 32f)
        val prevZ = itemRender.zLevel

        itemRender.zLevel = 0.0f

        itemRender.renderItemAndEffectIntoGUI(stack, x, y)

        if (valueSetting.isToggled()) {
            itemRender.renderItemOverlayIntoGUI(fr, stack, x, y, "")
        }

        RenderHelper.disableStandardItemLighting()
        GlStateManager.disableLighting()
        GlStateManager.popMatrix()
        itemRender.zLevel = prevZ
    }
}
