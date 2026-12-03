package com.shindoclient.gui.gamemenus.views

import com.shindoclient.Shindo
import com.shindoclient.ShindoMeta
import com.shindoclient.gui.gamemenus.ShindoScreen
import com.shindoclient.gui.gamemenus.MenuManager
import com.shindoclient.gui.gamemenus.ViewMenuButton
import com.shindoclient.gui.gamemenus.elements.ElementButton
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.lucide.Lucide
import com.shindoclient.management.nanovg.font.Shinconic
import net.minecraft.client.gui.GuiMultiplayer
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiSelectWorld
import net.minecraft.client.gui.ScaledResolution
import java.awt.Color


class MainMenuClassic : ShindoScreen {

    private val buttonSingleplayer: ElementButton
    private val buttonMultiplayer: ElementButton
    private val buttonSettings: ElementButton

    constructor(manager: MenuManager) :  super(manager, "") {


        addMenuAction(ViewMenuButton(Lucide.POWER, Color.RED, Runnable { mc.shutdown() }))
        addMenuAction(ViewMenuButton(Lucide.EDIT, Color.YELLOW, Runnable { setCurrentView(getViewByClass(BackgroundSelector::class.java)) }))

        // Main screen buttons
        buttonSingleplayer = ElementButton(TranslateText.SINGLEPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiSelectWorld(getMenuManager())) })
        buttonMultiplayer = ElementButton(TranslateText.MULTIPLAYER, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiMultiplayer(getMenuManager())) })
        buttonSettings = ElementButton(TranslateText.SETTINGS, 0f, 0f, 180f, 20f, Runnable { mc.displayGuiScreen(GuiOptions(getMenuManager(), mc.gameSettings)) })
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.getInstance()
        val nvg: NanoVGManager = instance.getNanoVGManager()
        nvg.setupAndDraw(Runnable { drawNanoVG(nvg, mouseX, mouseY) })
    }

    private fun drawNanoVG(nvg: NanoVGManager, mouseX: Int, mouseY: Int) {
        val sr = ScaledResolution(mc)

        val yPos = sr.scaledHeight / 2f - 22
        val iconY = sr.scaledHeight / 2f - (nvg.getTextHeight(Shinconic.SHINDO, 54f, Fonts.SHINCONIC) / 2) - 40

        nvg.drawCenteredText(Shinconic.SHINDO, sr.scaledWidth / 2f, iconY, Color.WHITE, 54f, Fonts.SHINCONIC)

        buttonSingleplayer.setPosition(sr.scaledWidth / 2f - (180 / 2f), yPos)
        buttonMultiplayer.setPosition(sr.scaledWidth / 2f - (180 / 2f), yPos + 26)
        buttonSettings.setPosition(sr.scaledWidth / 2f - (180 / 2f), yPos + (26 * 2))

        buttonSingleplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonMultiplayer.render(nvg, mouseX.toFloat(), mouseY.toFloat())
        buttonSettings.render(nvg, mouseX.toFloat(), mouseY.toFloat())

        val copyright = "Copyright Mojang AB. Do not distribute!"
        nvg.drawText(copyright, sr.scaledWidth - (nvg.getTextWidth(copyright, 9f, Fonts.REGULAR)) - 4, (sr.scaledHeight - 12).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
        nvg.drawText("ShindoClient v" + ShindoMeta.VERSION_NUMBER, 4f, (sr.scaledHeight - 12).toFloat(), Color.WHITE, 9f, Fonts.REGULAR)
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