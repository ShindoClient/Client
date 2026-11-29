package com.shindoclient.gui.mainmenu

import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.client.Minecraft

open class MainMenuScene(private val parent: GuiGlideMainMenu) {
    var mc: Minecraft? = Minecraft.getMinecraft()

    val animation: SimpleAnimation = SimpleAnimation()

    open fun initScene() {}

    fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun handleInput() {}

    fun onGuiClosed() {}

    fun onSceneClosed() {}

    fun getParent(): GuiGlideMainMenu? {
        return parent
    }

    fun setCurrentScene(scene: MainMenuScene?) {
        parent.setCurrentScene(scene)
    }

    val backgroundColor: Color?
        get() = parent.getBackgroundColor()

    fun getSceneByClass(clazz: Class<out MainMenuScene?>?): MainMenuScene? {
        return parent.getSceneByClass(clazz)
    }
}
