package com.shindoclient.gui.gamemenus

import com.shindoclient.Shindo
import com.shindoclient.animation.simple.SimpleAnimation
import net.minecraft.client.Minecraft

import java.awt.Color

abstract class ShindoScreen {

    var mc: Minecraft = Minecraft.getMinecraft()
    private val menuManager: MenuManager
    private val animation = SimpleAnimation()
    private val menuName: String?
    private val viewMenuButtons: MutableList<ViewMenuButton> = ArrayList()

    constructor(manager: MenuManager, menuName: String?) {
        this.menuManager = manager
        this.menuName = menuName
    }

    protected fun addMenuAction(action: ViewMenuButton) {
        this.viewMenuButtons.add(action)
    }

    protected fun clearMenuActions() {
        this.viewMenuButtons.clear()
    }

    fun getMenuActions(): MutableList<ViewMenuButton> {
        return viewMenuButtons
    }

    fun initScene() {}

    open fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun keyTyped(typedChar: Char, keyCode: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    fun handleInput() {}

    fun onGuiClosed() {}

    fun onSceneClosed() {}

    fun getMenuManager(): MenuManager {
        return menuManager
    }

    fun setCurrentView(view: ShindoScreen?) {
        menuManager.setCurrentView(view)
    }

    fun getBackgroundColor(): Color {
        return menuManager.getBackgroundColor()
    }

    fun getAnimation(): SimpleAnimation {
        return animation
    }

    fun getViewByClass(clazz: Class<out ShindoScreen>?): ShindoScreen? {
        return menuManager.getViewByClass(clazz)
    }

    fun getMenuName(): String? {
        return this.menuName
    }

    fun setMenu(instance: Shindo) {
        menuManager.setView(instance)
    }
}