package com.shindoclient.gui.modmenu.category.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import com.shindoclient.animation.normal.Animation
import com.shindoclient.gui.modmenu.category.impl.setting.SettingScene
import com.shindoclient.gui.modmenu.GuiModMenu
import com.shindoclient.animation.normal.other.SmoothStepAnimation
import com.shindoclient.gui.modmenu.category.impl.setting.impl.DesignScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.LanguageScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.GeneralScene
import com.shindoclient.gui.modmenu.category.impl.setting.impl.AboutScene
import com.shindoclient.animation.normal.Direction
import com.shindoclient.gui.modmenu.category.Category
import com.shindoclient.management.color.palette.ColorType
import org.lwjgl.input.Keyboard
import java.util.ArrayList

class SettingCategory(parent: GuiModMenu) : Category(parent, TranslateText.SETTINGS, LegacyIcon.SETTINGS, false, false) {
    private var sceneAnimation: Animation? = null

    private val scenes = ArrayList<SettingScene>()
    private var currentScene: SettingScene? = null

    init {
        scenes.add(DesignScene(this))
        scenes.add(LanguageScene(this))
        scenes.add(GeneralScene(this))
        scenes.add(AboutScene(this))
    }

    override fun initGui() {
        sceneAnimation = SmoothStepAnimation(260, 1.0)
        sceneAnimation!!.setValue(1.0)

        for (scene in scenes) {
            scene.initGui()
        }
    }

    override fun initCategory() {
        scroll.resetAll()
        sceneAnimation = SmoothStepAnimation(260, 1.0)
        sceneAnimation!!.setValue(1.0)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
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
            nvg.drawText(scene.getIcon(), (this.getX() + 26).toFloat(), this.getY() + offsetY + 13f, palette.getFontColor(ColorType.DARK), 14f, Fonts.ICON_OUTLINE)
            nvg.drawText(scene.getName(), (this.getX() + 47).toFloat(), this.getY() + offsetY + 9f, palette.getFontColor(ColorType.DARK), 12.5f, Fonts.MEDIUM)
            nvg.drawText(scene.getDescription(), (this.getX() + 47).toFloat(), this.getY() + offsetY + 23, palette.getFontColor(ColorType.NORMAL), 7.5f, Fonts.REGULAR)
            nvg.drawText(LegacyIcon.CHEVRON_RIGHT, (this.getX() + this.getWidth() - 32).toFloat(), this.getY() + offsetY + 15, palette.getFontColor(ColorType.NORMAL), 10f, Fonts.LEGACYICON)

            offsetY += 50f
        }

        nvg.restore()

        nvg.save()
        nvg.translate((sceneAnimation!!.getValue() * 600).toFloat(), 0f)

        if (currentScene != null) {
            currentScene!!.drawScreen(mouseX, mouseY, partialTicks)
        }

        nvg.restore()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        var offsetY = 15f

        for (scene in scenes) {
            if (!scene.shouldShow()) continue

            if (MouseUtils.isInside(mouseX, mouseY, (this.getX() + 15).toDouble(), (this.getY() + offsetY).toDouble(), (this.getWidth() - 30).toDouble(), 40.0) && mouseButton == 0 && currentScene == null) {
                currentScene = scene
                this.setCanClose(false)
                sceneAnimation!!.setDirection(Direction.BACKWARDS)
            }

            offsetY += 50f
        }

        if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
            currentScene!!.mouseClicked(mouseX, mouseY, mouseButton)
        }

        if (!MouseUtils.isInside(mouseX, mouseY, this.getX().toDouble(), this.getY().toDouble(), this.getWidth().toDouble(), this.getHeight()
                .toDouble()) && mouseButton == 0
        ) {
            sceneAnimation!!.setDirection(Direction.FORWARDS)
        }

        if (currentScene != null && mouseButton == 3 || mouseButton == 1) {
            sceneAnimation!!.setDirection(Direction.FORWARDS)
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
            currentScene!!.mouseReleased(mouseX, mouseY, mouseButton)
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (currentScene != null && keyCode == Keyboard.KEY_ESCAPE) {
            sceneAnimation!!.setDirection(Direction.FORWARDS)
        }
        if (currentScene != null && sceneAnimation!!.isDone(Direction.BACKWARDS)) {
            currentScene!!.keyTyped(typedChar, keyCode)
        }
    }

    val sceneX: Int
        get() = getX() + 15

    val sceneY: Int
        get() = getY() + 15

    val sceneWidth: Int
        get() = getWidth() - 30

    val sceneHeight: Int
        get() = getHeight() - 30
}
