package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.utils.PlayerUtils
import com.shindoclient.events.impl.EventKey
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import net.minecraft.init.Items
import org.lwjgl.input.Keyboard

class QuickSwitchMod : Mod(Icons.TABLE_SWITCH_24, TranslateText.QUICK_SWITCH, TranslateText.QUICK_SWITCH_DESCRIPTION, ModCategory.PLAYER, "itemhotkey", true) {
    private val swordSetting = KeybindSetting(TranslateText.SWORD, this, Keyboard.KEY_NONE)
    private val blockSetting = KeybindSetting(TranslateText.BLOCK, this, Keyboard.KEY_NONE)
    private val rodSetting = KeybindSetting(TranslateText.ROD, this, Keyboard.KEY_NONE)
    private val axeSetting = KeybindSetting(TranslateText.AXE, this, Keyboard.KEY_NONE)
    private val pickaxeSetting = KeybindSetting(TranslateText.PICKAXE, this, Keyboard.KEY_NONE)
    private val bowSetting = KeybindSetting(TranslateText.BOW, this, Keyboard.KEY_NONE)

    @EventTarget fun onKey(event: EventKey) {
        if (event.getKeyCode() == swordSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getBestSword(mc.thePlayer))
        }

        if (event.getKeyCode() == blockSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getBestBlock(mc.thePlayer))
        }

        if (event.getKeyCode() == rodSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getItemSlot(Items.fishing_rod))
        }

        if (event.getKeyCode() == axeSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getBestAxe(mc.thePlayer))
        }

        if (event.getKeyCode() == pickaxeSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getBestPickaxe(mc.thePlayer))
        }

        if (event.getKeyCode() == bowSetting.getKeyCode()) {
            setCurrentItem(PlayerUtils.getBestBow(mc.thePlayer))
        }
    }

    private fun setCurrentItem(slot: Int) {
        mc.thePlayer.inventory.currentItem = slot
    }
}
