package com.shindoclient.gui.modmenu.category.impl.setting

import com.shindoclient.management.language.TranslateText
import com.shindoclient.gui.modmenu.category.impl.SettingCategory

open class SettingScene(
    private val parent: SettingCategory,
    private val nameTranslate: TranslateText,
    private val descriptionTranslate: TranslateText,
    val icon: String?,
    show: Boolean
) {
    private var show = true

    init {
        this.show = show
    }

    open fun initGui() {}

    open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

    open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

    open fun keyTyped(typedChar: Char, keyCode: Int) {}

    val name: String?
        get() = nameTranslate.getText()

    val description: String?
        get() = descriptionTranslate.getText()

    fun shouldShow(): Boolean {
        return show
    }

    val x: Int
        get() = parent.getSceneX()

    val y: Int
        get() = parent.getSceneY()

    val width: Int
        get() = parent.getSceneWidth()

    val height: Int
        get() = parent.getSceneHeight()
}
