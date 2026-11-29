package com.shindoclient.gui.gamemenus

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.Shindo
import net.minecraft.client.Minecraft
import java.util.ArrayList

abstract class GlideScreen(private val menuManager: MenuManager, val menuName: String?) {
    var mc: Minecraft? = Minecraft.getMinecraft()
    val animation: SimpleAnimation = SimpleAnimation()
    val menuActions: MutableList<ViewMenuButton?> = ArrayList<ViewMenuButton?>()

    protected fun addMenuAction(action: ViewMenuButton?) {
        this.menuActions.add(action)
    }

    protected fun clearMenuActions() {
        this.menuActions.clear()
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

    fun getMenuManager(): MenuManager? {
        return menuManager
    }

    fun setCurrentView(view: GlideScreen?) {
        menuManager.setCurrentView(view)
    }

    val backgroundColor: Color?
        get() = menuManager.getBackgroundColor()

    fun getViewByClass(clazz: Class<out GlideScreen?>?): GlideScreen? {
        return menuManager.getViewByClass(clazz)
    }

    fun setMenu(instance: Shindo) {
        menuManager.setView(instance)
    }
}