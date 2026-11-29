package com.shindoclient.gui.modmenu.category

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.animation.ColorAnimation
import net.minecraft.client.Minecraft
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.ui.comp.impl.field.CompSearchBox

open class Category(
    private val parent: GuiModMenu,
    private val nameTranslate: TranslateText,
    val icon: String?,
    val isShowSearchBox: Boolean,
    val isShowTitle: Boolean
) {
    var mc: Minecraft? = Minecraft.getMinecraft()

    val textAnimation: SimpleAnimation = SimpleAnimation()
    val textColorAnimation: ColorAnimation = ColorAnimation()
    val categoryAnimation: SimpleAnimation = SimpleAnimation()

    var isInitialized: Boolean = false

    var scroll: Scroll?

    init {
        this.scroll = parent.getScroll()
    }

    open fun initGui() {}

    open fun initCategory() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    val name: String?
        get() = nameTranslate.getText()

    val nameKey: String?
        get() = nameTranslate.getKey()

    val x: Int
        get() = parent.getX() + 32

    val y: Int
        get() {
            val yOff = if (this.isShowTitle) 31 else 0
            return parent.getY() + yOff
        }

    val width: Int
        get() = parent.getWidth() - 32

    val height: Int
        get() {
            val yOff = if (this.isShowTitle) 31 else 0
            return parent.getHeight() - yOff
        }

    val searchBox: CompSearchBox?
        get() = parent.getSearchBox()

    var isCanClose: Boolean
        get() = parent.isCanClose()
        set(canClose) {
            parent.setCanClose(canClose)
        }
}
