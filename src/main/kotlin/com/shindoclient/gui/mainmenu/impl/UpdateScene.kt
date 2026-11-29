package com.shindoclient.gui.mainmenu.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import eu.shoroa.contrib.render.Blur
import com.shindoclient.ShindoMeta
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.awt.Desktop
import java.lang.Exception
import java.net.URI

class UpdateScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)

        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()

        nvg.setupAndDraw(Runnable { drawNanoVG(mouseX, mouseY, sr, instance, nvg) })
    }

    private fun drawNanoVG(mouseX: Int, mouseY: Int, sr: ScaledResolution, instance: Shindo, nvg: NanoVGManager) {
        nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight().toFloat(), Color(0, 0, 0, 100))
        val acWidth = 220
        val acHeight = 190
        val acX = sr.getScaledWidth() / 2 - (acWidth / 2)
        val acY = sr.getScaledHeight() / 2 - (acHeight / 2)
        val u = instance.getUpdateInstance()
        Blur.drawBlurMod(acX.toFloat(), acY.toFloat(), acWidth.toFloat(), acHeight.toFloat(), 8f)
        nvg.drawRoundedRect(acX.toFloat(), acY.toFloat(), acWidth.toFloat(), acHeight.toFloat(), 8f, this.getBackgroundColor())
        nvg.drawCenteredText("Update Available", (acX + (acWidth / 2)).toFloat(), (acY + 12).toFloat(), Color.WHITE, 14f, Fonts.MEDIUM)
        nvg.drawCenteredText("Would you like to update?", (acX + (acWidth / 2)).toFloat(), (acY + 30).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawCenteredText(ShindoMeta.VERSION_NUMBER + " -> " + u.getVersionString(), (acX + (acWidth / 2)).toFloat(), (acY + 48).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawCenteredText(ShindoMeta.VERSION_IDENTIFIER.toString() + " -> " + u.getBuildID(), (acX + (acWidth / 2)).toFloat(), (acY + 60).toFloat(), Color.WHITE, 5f, Fonts.REGULAR)
        nvg.drawRoundedRect((acX + acWidth / 2 - 90).toFloat(), (acY + acHeight - 64).toFloat(), 180f, 20f, 4.5f, this.getBackgroundColor())
        nvg.drawCenteredText("Go to update", (acX + acWidth / 2).toFloat(), acY + acHeight - 54 - (nvg.getTextHeight("Go to update", 9.5f, Fonts.REGULAR) / 2), Color.WHITE, 9.5f, Fonts.REGULAR)
        nvg.drawRoundedRect((acX + acWidth / 2 - 90).toFloat(), (acY + acHeight - 32).toFloat(), 180f, 20f, 4.5f, this.getBackgroundColor())
        nvg.drawCenteredText("Maybe Later", (acX + acWidth / 2).toFloat(), acY + acHeight - 22 - (nvg.getTextHeight("Maybe Later", 9.5f, Fonts.REGULAR) / 2), Color.WHITE, 9.5f, Fonts.REGULAR)
    }

    fun exitGui() {
        val instance: Shindo = Shindo.Companion.getInstance()
        instance.setUpdateNeeded(false)
        this.setCurrentScene(this.getSceneByClass(MainScene::class.java))
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (mouseButton == 0) {
            val sr = ScaledResolution(mc)
            val acWidth = 220
            val acHeight = 190
            val acX = sr.getScaledWidth() / 2 - (acWidth / 2)
            val acY = sr.getScaledHeight() / 2 - (acHeight / 2)
            val instance: Shindo = Shindo.Companion.getInstance()
            if (MouseUtils.isInside(mouseX, mouseY, (acX + acWidth / 2 - 90).toDouble(), (acY + acHeight - 64).toDouble(), 180.0, 20.0)) {
                try {
                    Desktop.getDesktop().browse(URI(instance.getUpdateInstance().getUpdateLink()))
                } catch (ignored: Exception) {
                }
            }
            if (MouseUtils.isInside(mouseX, mouseY, (acX + acWidth / 2 - 90).toDouble(), (acY + acHeight - 32).toDouble(), 180.0, 20.0)) {
                exitGui()
            }
        }
    }

    override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            exitGui()
        }
    }
}
