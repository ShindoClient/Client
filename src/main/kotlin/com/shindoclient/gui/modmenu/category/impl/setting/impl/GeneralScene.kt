package com.shindoclient.gui.modmenu.category.impl.setting.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.gui.modmenu.category.impl.SettingCategory
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.management.color.palette.ColorPalette
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.impl.InternalSettingsMod
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.ui.comp.Comp
import com.shindoclient.ui.comp.impl.CompDropdown
import com.shindoclient.ui.comp.impl.CompKeybind
import com.shindoclient.ui.comp.impl.CompToggleButton
import kotlin.math.roundToInt


class GeneralScene(parent: SettingCategory): SettingScene(parent, TranslateText.GENERAL, TranslateText.GENERAL_DESCRIPTION, Lucide.List, true) {

	private val pushAnimation = SimpleAnimation(0f)

	private lateinit var modMenuKeybind: CompKeybind
	private lateinit var clickEffectSetting: CompToggleButton
	private lateinit var soundsUISetting: CompToggleButton
	private lateinit var mcFontSetting: CompToggleButton
	private lateinit var languageDropdown: CompDropdown

	override fun initGui() {

		modMenuKeybind = CompKeybind(75f, InternalSettingsMod.getInstance().getModMenuKeybindSetting())
		clickEffectSetting = CompToggleButton(InternalSettingsMod.getInstance().getClickEffectsSetting())
		soundsUISetting = CompToggleButton(InternalSettingsMod.getInstance().getSoundsUISetting())
		mcFontSetting = CompToggleButton(InternalSettingsMod.getInstance().getMCHUDFont())
		languageDropdown = CompDropdown(125f, InternalSettingsMod.getInstance().getLanguageSetting())
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val colorManager = instance.getColorManager()
		val palette = colorManager.getPalette()
		var offsetY = 0
		drawItemInList(TranslateText.LANGUAGE.getText(), TranslateText.LANGUAGE_DESCRIPTION.getText(), this.getY().toFloat(), 0.toFloat(), 137f, languageDropdown, nvg, palette, mouseX, mouseY, partialTicks)
		offsetY += 51
		// Rows below are pushed down while the language dropdown is open, so the list never overlaps them
		pushAnimation.setAnimation(languageDropdown.getOpenHeight(), 16.0)
		offsetY += pushAnimation.value.roundToInt()
		drawItemInList(TranslateText.OPEN_MOD_MENU.getText(), "Choose which key should open this GUI", this.getY().toFloat(), offsetY.toFloat(), 87f, modMenuKeybind, nvg, palette, mouseX, mouseY, partialTicks)
		offsetY += 51
		drawItemInList(TranslateText.CLICK_EFFECT.getText(), TranslateText.CLICK_EFFECT_DESCRIPTION.getText(), this.getY().toFloat(), offsetY.toFloat(), 46f, clickEffectSetting, nvg, palette, mouseX, mouseY, partialTicks)
		offsetY += 51
		drawItemInList(TranslateText.UI_SOUNDS.getText(), TranslateText.UI_SOUNDS_DESCRIPTION.getText(), this.getY().toFloat(), offsetY.toFloat(), 46f, soundsUISetting, nvg, palette, mouseX, mouseY, partialTicks)
		offsetY += 51
		drawItemInList(TranslateText.MC_FONT.getText(), "If the client should use the minecraft font for the hud", this.getY().toFloat(), offsetY.toFloat(), 46f, mcFontSetting, nvg, palette, mouseX, mouseY, partialTicks)
		offsetY += 51

	}

	private fun drawItemInList(
		title: String,
		description: String,
		y: Float,
		offset: Float,
		xRemove: Float,
		comp: Comp,
		nvg: NanoVGManager,
		palette: ColorPalette,
		mouseX: Int,
		mouseY: Int,
		partialTicks: Float,
	) {
		nvg.drawCardShell(this.getX().toFloat(), y + offset, this.getWidth().toFloat(), 41f, 6f, 7, 1.5f, palette.getBackgroundColor(ColorType.DARK), palette.getBackgroundColor(ColorType.LIGHT))
		nvg.drawText(title, (this.getX() + 8).toFloat(), y + 9.5f + offset, palette.getFontColor(ColorType.DARK), 12.5f, Fonts.MEDIUM)
		nvg.drawText(description, (this.getX() + 8).toFloat(), y + 23.5f + offset, palette.getFontColor(ColorType.NORMAL), 7.5f, Fonts.REGULAR)
		comp.setX(this.getX() + this.getWidth() - xRemove)
		comp.setY(y + 12.5f + offset)
		comp.draw(mouseX, mouseY, partialTicks)
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		languageDropdown.mouseClicked(mouseX, mouseY, mouseButton)
		modMenuKeybind.mouseClicked(mouseX, mouseY, mouseButton)
		clickEffectSetting.mouseClicked(mouseX, mouseY, mouseButton)
		soundsUISetting.mouseClicked(mouseX, mouseY, mouseButton)
		mcFontSetting.mouseClicked(mouseX, mouseY, mouseButton)
	}

	fun isBinding(): Boolean {
		return modMenuKeybind != null && modMenuKeybind.isBinding()
	}

	override fun isCapturingInput(): Boolean {
		return isBinding()
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		if (modMenuKeybind != null && modMenuKeybind.isBinding()) {
			modMenuKeybind.keyTyped(typedChar, keyCode)
		}
	}


}
