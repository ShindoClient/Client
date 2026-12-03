package com.shindoclient.gui.modmenu.category

import com.shindoclient.animation.ColorAnimation
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.management.language.TranslateText
import com.shindoclient.ui.comp.impl.field.CompSearchBox
import com.shindoclient.utils.mouse.Scroll
import net.minecraft.client.Minecraft


open class Category {

    @JvmField var mc: Minecraft = Minecraft.getMinecraft()
    @JvmField var scroll: Scroll

    private val icon: String
    private val parent: GuiModMenu
    private val nameTranslate: TranslateText

    private val textAnimation = SimpleAnimation()
    private val textColorAnimation = ColorAnimation()
    private val categoryAnimation = SimpleAnimation()

    private var initialized: Boolean
    private val showSearchBox: Boolean
    private val showTitle: Boolean

    constructor(parent: GuiModMenu, nameTranslate: TranslateText, icon: String, showSearchBox: Boolean, showTitle: Boolean) {
        this.nameTranslate = nameTranslate
        this.parent = parent
        this.icon = icon
        this.initialized = false
        this.scroll = parent.getScroll()
        this.showSearchBox = showSearchBox
        this.showTitle = showTitle
    }

    open fun initGui() {}

    open fun initCategory() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    fun getName(): String {
        return nameTranslate.getText()
    }

    fun getNameKey(): String {
        return nameTranslate.getKey()
    }

    fun getIcon(): String {
        return icon
    }

    fun getX(): Int {
        return parent.getX() + 32
    }

    fun getY(): Int {
        val yOff = if (showTitle) 31 else 0
        return parent.getY() + yOff
    }

    fun getWidth(): Int {
        return parent.getWidth() - 32
    }

    fun getHeight(): Int {
        val yOff = if (showTitle) 31 else 0
        return parent.getHeight() - yOff
    }

    fun getTextColorAnimation(): ColorAnimation {
        return textColorAnimation
    }

    fun getTextAnimation(): SimpleAnimation {
        return textAnimation
    }

    fun isInitialized(): Boolean {
        return initialized
    }

    fun setInitialized(initialized: Boolean) {
        this.initialized = initialized
    }

    fun getCategoryAnimation(): SimpleAnimation {
        return categoryAnimation
    }

    fun isShowSearchBox(): Boolean {
        return showSearchBox
    }

    fun isShowTitle(): Boolean {
        return showTitle
    }

    fun getSearchBox(): CompSearchBox {
        return parent.getSearchBox()
    }

    fun isCanClose(): Boolean {
        return parent.isCanClose()
    }

    fun setCanClose(canClose: Boolean) {
        parent.setCanClose(canClose)
    }
}
