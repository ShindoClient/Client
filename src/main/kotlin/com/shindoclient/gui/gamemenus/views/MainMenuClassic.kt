package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.language.TranslateText
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.ShindoMeta
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiMultiplayer
import net.minecraft.client.gui.GuiSelectWorld
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.GlideScreen
import com.shindoclient.gui.gamemenus.elements.ElementButton
import com.shindoclient.gui.gamemenus.ViewMenuButton
import java.awt.Color

class MainMenuClassic(manager: MenuManager?) : GlideScreen(manager, "") {
    private val buttonSingleplayer: ElementButton
    private val buttonMultiplayer: ElementButton
    private val buttonSettings: ElementButton

    init {
        addMenuAction(ViewMenuButton(Icons.POWER_24, Color.RED, Runnable { System.exit(0) }))
        addMenuAction(ViewMenuButton(Icons.IMAGE_EDIT_20, Color.YELLOW, Runnable { setCurrentView(getViewByClass(BackgroundSelector::class.java)) }))

        // Main screen buttons
        buttonSingleplayer = ElementButton(TranslateText.SINGLEPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiSelectWorld(getMenuManager())) })
        buttonMultiplayer = ElementButton(TranslateText.MULTIPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiMultiplayer(getMenuManager())) })
        buttonSettings = ElementButton(TranslateText.SETTINGS, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiOptions(getMenuManager(), mc.gameSettings)) })
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        nvg.setupAndDraw(Runnable { drawNanoVG(nvg, mouseX, mouseY) })
    }

    private fun drawNanoVG(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
        val sr = ScaledResolution(mc)

        val yPos = sr.getScaledHeight() / 2f - 22
        val iconY = sr.getScaledHeight() / 2f - (nvg.getTextHeight(Icons.GLIDE, 54f, Fonts.GLICONIC) / 2) - 40

        nvg.drawCenteredText(Icons.GLIDE, sr.getScaledWidth() / 2f, iconY, Color.WHITE, 54f, Fonts.GLICONIC)

        buttonSingleplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos)
        buttonMultiplayer.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + 26)
        buttonSettings.setPosition(sr.getScaledWidth() / 2f - (180 / 2f), yPos + (26 * 2))

        buttonSingleplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonMultiplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonSettings.render(nvg, mouseX.toFloat(), mouseY.toFloat())

        val copyright = "Copyright Mojang AB. Do not distribute!"
        nvg.drawText(copyright, sr.getScaledWidth() - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.getScaledHeight() - 12).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawText("GlideClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.getScaledHeight() - 12).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        buttonSingleplayer.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        buttonMultiplayer.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        buttonSettings.mouseClicked(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        super.mouseClicked(mouseX, mouseY, mouseButton)
    }

    override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        buttonSingleplayer.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        buttonMultiplayer.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
        buttonSettings.mouseReleased(mouseX.toFloat(), mouseY.toFloat(), mouseButton)
    }
}