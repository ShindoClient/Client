package com.shindoclient.gui.mainmenu

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.client.Minecraft
import java.awt.Color

open class MainMenuScene {

    var mc: Minecraft = Minecraft.getMinecraft()
    private var parent: GuiGlideMainMenu
    private var animation = SimpleAnimation()

    constructor(parent: GuiGlideMainMenu) {
        this.parent = parent
    }

    open fun initScene() {}

    fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun handleInput() {}

    fun onGuiClosed() {}

    fun onSceneClosed() {}

    fun getParent(): GuiGlideMainMenu {
        return parent
    }

    fun setCurrentScene(scene: MainMenuScene?) {
        parent.setCurrentScene(scene)
    }

    fun getBackgroundColor(): Color {
        return parent.getBackgroundColor()
    }

    fun getAnimation(): SimpleAnimation {
        return animation
    }

    fun getSceneByClass(clazz: Class<out MainMenuScene>?): MainMenuScene? {
        return parent.getSceneByClass(clazz)
    }

}
