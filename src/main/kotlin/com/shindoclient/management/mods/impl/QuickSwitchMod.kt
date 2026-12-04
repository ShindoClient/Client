package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventKey
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.mods.settings.impl.KeybindSetting
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.utils.PlayerUtils
import net.minecraft.init.Items
import org.lwjgl.input.Keyboard

class QuickSwitchMod: Mod(Lucide.TABLE_SWITCH_24, TranslateText.QUICK_SWITCH, TranslateText.QUICK_SWITCH_DESCRIPTION, ModCategory.PLAYER, "itemhotkey", true) {
	private val swordSetting = KeybindSetting(TranslateText.SWORD, this, Keyboard.KEY_NONE)
	private val blockSetting = KeybindSetting(TranslateText.BLOCK, this, Keyboard.KEY_NONE)
	private val rodSetting = KeybindSetting(TranslateText.ROD, this, Keyboard.KEY_NONE)
	private val axeSetting = KeybindSetting(TranslateText.AXE, this, Keyboard.KEY_NONE)
	private val pickaxeSetting = KeybindSetting(TranslateText.PICKAXE, this, Keyboard.KEY_NONE)
	private val bowSetting = KeybindSetting(TranslateText.BOW, this, Keyboard.KEY_NONE)

	@EventTarget
	fun onKey(event: EventKey) {
		if (event.keyCode == swordSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getBestSword(mc.thePlayer))
		}

		if (event.keyCode == blockSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getBestBlock(mc.thePlayer))
		}

		if (event.keyCode == rodSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getItemSlot(Items.fishing_rod))
		}

		if (event.keyCode == axeSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getBestAxe(mc.thePlayer))
		}

		if (event.keyCode == pickaxeSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getBestPickaxe(mc.thePlayer))
		}

		if (event.keyCode == bowSetting.getKeyCode()) {
			setCurrentItem(PlayerUtils.getBestBow(mc.thePlayer))
		}
	}

	private fun setCurrentItem(slot: Int) {
		mc.thePlayer.inventory.currentItem = slot
	}
}
