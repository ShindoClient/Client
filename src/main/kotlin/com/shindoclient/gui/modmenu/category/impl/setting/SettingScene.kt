package com.shindoclient.gui.modmenu.category.impl.setting

import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.lucide.LucideGlyph


open class SettingScene {
	private val parent: SettingCategory
	private val icon: LucideGlyph
	private val nameTranslate: TranslateText
	private val descriptionTranslate: TranslateText
	private var show = true

	constructor(parent: SettingCategory, nameTranslate: TranslateText, descriptionTranslate: TranslateText, icon: LucideGlyph, show: Boolean) {
		this.parent = parent
		this.nameTranslate = nameTranslate
		this.descriptionTranslate = descriptionTranslate
		this.icon = icon
		this.show = show
	}

	open fun initGui() {}

	open fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {}

	open fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {}

	open fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {}

	open fun keyTyped(typedChar: Char, keyCode: Int) {}

	fun getIcon(): LucideGlyph {
		return icon
	}

	fun getName(): String {
		return nameTranslate.getText()
	}

	fun getDescription(): String {
		return descriptionTranslate.getText()
	}

	fun shouldShow(): Boolean {
		return show
	}

	fun getX(): Int {
		return parent.getSceneX()
	}

	fun getY(): Int {
		return parent.getSceneY()
	}

	fun getWidth(): Int {
		return parent.getSceneWidth()
	}

	fun getHeight(): Int {
		return parent.getSceneHeight()
	}
}
