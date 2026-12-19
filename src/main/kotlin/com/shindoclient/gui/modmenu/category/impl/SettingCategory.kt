package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo.Companion.getInstance
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.Direction
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.dsl.drawIcon
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.AboutScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.DesignScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.GeneralScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.LanguageScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.debug.LucideGalleryScene
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.Lucide
import com.shindoclient.utils.mouse.MouseUtils.isInside
import org.lwjgl.input.Keyboard


class SettingCategory(parent: GuiModMenu): Category(parent, TranslateText.SETTINGS, Lucide.Settings, false, false) {


	private val scenes = ArrayList<SettingScene>()

	private var sceneAnimation: Animation? = null
	private var currentScene: SettingScene? = null

	init {
		scenes.add(DesignScene(this))
		scenes.add(LanguageScene(this))
		scenes.add(GeneralScene(this))
		scenes.add(AboutScene(this))
		scenes.add(LucideGalleryScene(this))
	}

	override fun initGui() {
		sceneAnimation = SmoothStepAnimation(260, 1.0)
		sceneAnimation!!.value = 1.0

		for (scene in scenes) {
			scene.initGui()
		}
	}

	override fun initCategory() {
		scroll.resetAll()
		sceneAnimation = SmoothStepAnimation(260, 1.0)
		sceneAnimation!!.value = 1.0
	}

	override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
		val instance = getInstance()
		val nvg = instance.getNanoVGManager()
		val palette = instance.getColorManager().getPalette()

		var offsetY = 15f

		if (sceneAnimation!!.isDone(Direction.FORWARDS)) {
			this.setCanClose(true)
			currentScene = null
		}

		nvg.save()
		nvg.translate(-(600 - (sceneAnimation!!.getValue() * 600)).toFloat(), 0f)

		for (scene in scenes) {
			if (!scene.shouldShow()) continue

			nvg.drawRoundedRect((this.getX() + 15).toFloat(), this.getY() + offsetY, (this.getWidth() - 30).toFloat(), 40f, 8f, palette.getBackgroundColor(ColorType.DARK))
			nvg.drawIcon(scene.getIcon(), this.getX() + 26, this.getY() + offsetY + 13f, palette.getFontColor(ColorType.DARK), 14)
			nvg.drawText(scene.getName(), (this.getX() + 47).toFloat(), this.getY() + offsetY + 9f, palette.getFontColor(ColorType.DARK), 12.5f, Fonts.MEDIUM)
			nvg.drawText(scene.getDescription(), (this.getX() + 47).toFloat(), this.getY() + offsetY + 23, palette.getFontColor(ColorType.NORMAL), 7.5f, Fonts.REGULAR)
			nvg.drawIcon(Lucide.ChevronRight, this.getX() + this.getWidth() - 32, this.getY() + offsetY + 15, palette.getFontColor(ColorType.NORMAL), 10)

			offsetY += 50f
		}

		nvg.restore()

		nvg.save()
		nvg.translate((sceneAnimation!!.getValue() * 600).toFloat(), 0f)

		currentScene?.drawScreen(mouseX, mouseY, partialTicks)

		nvg.restore()
	}

	override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
		var offsetY = 15f

		for (scene in scenes) {
			if (!scene.shouldShow()) continue

			if (isInside(mouseX, mouseY, (this.getX() + 15).toDouble(), (this.getY() + offsetY).toDouble(), (this.getWidth() - 30).toDouble(), 40.0) && mouseButton == 0 && currentScene == null) {
				currentScene = scene
				this.setCanClose(false)
				sceneAnimation!!.setDirection(Direction.BACKWARDS)
			}

			offsetY += 50f
		}

		if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
			currentScene!!.mouseClicked(mouseX, mouseY, mouseButton)
		}

		if (!isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight().toDouble()) && mouseButton == 0) {
			sceneAnimation!!.setDirection(Direction.FORWARDS)
		}

		if(currentScene != null && (mouseButton == 3 || mouseButton == 1)) {
			sceneAnimation!!.setDirection(Direction.FORWARDS)
		}
	}

	override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
		if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
			currentScene!!.mouseReleased(mouseX, mouseY, mouseButton)
		}
	}

	override fun keyTyped(typedChar: Char, keyCode: Int) {
		val binding = currentScene is GeneralScene && (currentScene as GeneralScene).isBinding()

		if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
			currentScene!!.keyTyped(typedChar, keyCode)
		}
		if (!binding && currentScene != null && keyCode == Keyboard.KEY_ESCAPE) {
			sceneAnimation!!.setDirection(Direction.FORWARDS)
		}
	}

	fun getSceneX(): Int {
		return getX() + 15
	}

	fun getSceneY(): Int {
		return getY() + 15
	}

	fun getSceneWidth(): Int {
		return getWidth() - 30
	}

	fun getSceneHeight(): Int {
		return getHeight() - 30
	}
}
