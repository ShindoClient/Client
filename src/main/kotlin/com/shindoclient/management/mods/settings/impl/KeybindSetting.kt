package com.shindoclient.management.mods.settings.impl

import com.shindoclient.Shindo
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.settings.Setting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Gui
import org.lwjgl.input.Keyboard


class KeybindSetting : Setting {

    private var defaultKeyCode
    private var keyCode: Int

    constructor(text: TranslateText, parent: Mod?, keyCode: Int) : super(text, parent) {

        this.defaultKeyCode = keyCode
        this.keyCode = keyCode

        Shindo.getInstance().getModManager().addSettings(this)
    }

    override fun reset() {
        this.keyCode = defaultKeyCode
    }

    fun getKeyCode(): Int {
        return keyCode
    }

    fun setKeyCode(keyCode: Int) {
        this.keyCode = keyCode
    }

    fun getDefaultKeyCode(): Int {
        return defaultKeyCode
    }

    fun isKeyDown(): Boolean {
        return Keyboard.isKeyDown(keyCode) && Minecraft.getMinecraft().currentScreen !is Gui
    }
}