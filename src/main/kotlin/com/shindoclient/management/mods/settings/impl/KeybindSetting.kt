package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import org.lwjgl.input.Keyboard

class KeybindSetting(text: TranslateText?, parent: Mod?, val defaultKeyCode: Int) : Setting(text, parent) {
    var keyCode: Int

    init {
        this.keyCode = defaultKeyCode

        Shindo.Companion.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.keyCode = defaultKeyCode
    }

    val isKeyDown: Boolean
        get() = Keyboard.isKeyDown(keyCode) && Minecraft.getMinecraft().currentScreen !is Gui
}