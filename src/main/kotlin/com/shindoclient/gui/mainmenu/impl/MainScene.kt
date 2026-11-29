package com.shindoclient.gui.mainmenu.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.gui.mainmenu.GuiGlideMainMenu
import com.shindoclient.gui.mainmenu.MainMenuScene
import com.shindoclient.gui.mainmenu.widget.WidgetPlayButton
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiMultiplayer
import net.minecraft.client.gui.GuiSelectWorld
import org.lwjgl.nanovg.NanoVG
import java.awt.Color

class MainScene(parent: GuiGlideMainMenu?) : MainMenuScene(parent) {
    private val buttonSingleplayer: WidgetPlayButton
    private val buttonMultiplayer: WidgetPlayButton
    private val buttonSettings: WidgetPlayButton

    init {
        buttonSettings = WidgetPlayButton(TranslateText.SETTINGS, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiOptions(this.getParent(), mc.gameSettings)) })
        buttonMultiplayer = WidgetPlayButton(TranslateText.MULTIPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiMultiplayer(this.getParent())) })
        buttonSingleplayer = WidgetPlayButton(TranslateText.SINGLEPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiSelectWorld(this.getParent())) })
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        if (instance.getUpdateNeeded()) {
            instance.setUpdateNeeded(false)
            this.setCurrentScene(this.getSceneByClass(UpdateScene::class.java))
        }
        val nvg = instance.getNanoVGManager()

        nvg.setupAndDraw(Runnable { drawNanoVG(nvg, mouseX, mouseY) })
    }

    private fun drawNanoVG(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
        val sr = ScaledResolution(mc)

        val yPos = sr.getScaledHeight() / 2f - 22
        val iconY = sr.getScaledHeight() / 2f - (nvg.getTextHeight(Icons.GLIDE, 54f, Fonts.GLICONIC) / 2) - 40

        nvg.drawBlurredText(Icons.GLIDE, sr.getScaledWidth() / 2f, iconY, Color(0, 0, 0, 180), 8f, 54f, NanoVG.NVG_ALIGN_CENTER or NanoVG.NVG_ALIGN_MIDDLE, Fonts.GLICONIC)
        nvg.drawCenteredText(Icons.GLIDE, sr.getScaledWidth() / 2f, iconY, Color.WHITE, 54f, Fonts.GLICONIC)

        buttonSingleplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos)
        buttonMultiplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + 26)
        buttonSettings.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + (26 * 2))

        buttonSingleplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonMultiplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonSettings.render(nvg, mouseX.toFloat(), mouseY.toFloat())
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (buttonSingleplayer.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) || buttonMultiplayer.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton) || buttonSettings.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)) {
            return
        }
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (buttonSingleplayer.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) || buttonMultiplayer.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton) || buttonSettings.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)) {
            return
        }
    }
}
