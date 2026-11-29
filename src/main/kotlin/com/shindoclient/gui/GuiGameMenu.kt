package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import com.shindoclient.utils.buffer.ScreenAnimation
import net.minecraft.client.gui.GuiOptions
import net.minecraft.client.gui.GuiMultiplayer
import com.shindoclient.animation.normal.easing.EaseLiner
import net.minecraft.client.gui.GuiShareToLan
import net.minecraft.client.gui.achievement.GuiStats
import net.minecraft.client.gui.achievement.GuiAchievements
import net.minecraft.client.gui.GuiMainMenu
import com.shindoclient.animation.normal.Direction
import net.minecraft.client.resources.I18n
import org.lwjgl.input.Keyboard
import java.awt.Color
import kotlin.math.min

class GuiGameMenu : GuiScreen() {
    var sr: ScaledResolution? = null
    private var introAnimation: Animation? = null
    private val screenAnimation = ScreenAnimation()
    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0
    private var centre = 0
    private var scaledWidth = 0
    private var scaledHeight = 0

    override fun initGui() {
        sr = ScaledResolution(mc)
        scaledWidth = sr!!.getScaledWidth()
        scaledHeight = sr!!.getScaledHeight()
        centre = scaledWidth / 2
        x = centre - 90
        y = (scaledHeight / 2) - 110
        width = 180
        height = 220

        introAnimation = EaseLiner(80, 1.0)
        introAnimation!!.setDirection(Direction.FORWARDS)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        drawRect(0, 0, mc.displayWidth, mc.displayHeight, -0x74000000)
        screenAnimation.wrap(Runnable { drawNanoVG(nvg) }, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 2 - introAnimation!!.getValueFloat(), min(introAnimation!!.getValueFloat(), 1f), false)
        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            this.mc.displayGuiScreen(null)
            this.mc.setIngameFocus()
        }
        super.drawScreen(mouseX, mouseY, partialTicks)
    }

    private fun drawNanoVG(nvg: NanoVGManager) {
        Blur.drawScreen(nvg, sr, introAnimation!!.getValueFloat() * 5)
        nvg.drawText(LegacyIcon.ARROW_LEFT, x.toFloat(), (y + 5).toFloat(), Color(255, 255, 255, 140), 11f, Fonts.LEGACYICON)
        nvg.drawCenteredText(I18n.format("menu.game"), centre.toFloat(), y + 5 + 6.5f, Color(255, 255, 255, 200), 13f, Fonts.SEMIBOLD)

        val standardPadding = 29.5f
        var offset = 29.5f
        drawButton(nvg, "Minecraft Options", LegacyIcon.SLIDERS, offset)
        offset += standardPadding
        if (this.mc.isSingleplayer() && !this.mc.getIntegratedServer().getPublic()) {
            drawButton(nvg, I18n.format("menu.shareToLan"), LegacyIcon.USERS, offset)
        } else {
            drawButton(nvg, TranslateText.EDIT_HUD.getText(), LegacyIcon.LAYOUT, offset)
        }
        offset += standardPadding
        drawButton(nvg, I18n.format("gui.stats"), LegacyIcon.ARCHIVE, offset)
        offset += standardPadding
        drawButton(nvg, I18n.format("gui.achievements"), LegacyIcon.MAP, offset)
        offset += standardPadding
        drawButton(nvg, TranslateText.OPEN_MOD_MENU.getText(), LegacyIcon.SHINDO, offset)
        offset += standardPadding
        drawButton(nvg, if (!this.mc.isIntegratedServerRunning()) I18n.format("menu.disconnect") else TranslateText.EXIT_WORLD_SINGLEPLAYER.getText(), LegacyIcon.LOGOUT, offset)
    }

    private fun drawButton(nvg: NanoVGManager, s: String?, i: String, offset: Float) {
        Blur.drawBlurRounded(x.toFloat(), y + offset, width.toFloat(), 22f, 6f)
        nvg.drawRoundedRect(x.toFloat(), y + offset, width.toFloat(), 22f, 6f, Color(230, 230, 230, 80))
        val startX = (nvg.getTextWidth(s, 9.5f, Fonts.MEDIUM) + 14) / 2
        nvg.drawText(i, centre - startX, y + offset + 6.5f, Color.WHITE, 9.5f, Fonts.LEGACYICON)
        nvg.drawText(s, centre - startX + 14, y + offset + 7f, Color.WHITE, 9.5f, Fonts.MEDIUM)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        if (mouseButton != 0) {
            return
        }
        val standardPadding = 29.5f
        var offset = standardPadding

        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
            this.mc.displayGuiScreen(GuiOptions(this, this.mc.gameSettings))
        }
        offset += standardPadding
        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            if (this.mc.isSingleplayer() && !this.mc.getIntegratedServer().getPublic()) {
                this.mc.displayGuiScreen(GuiShareToLan(this))
            } else {
                mc.displayGuiScreen(GuiEditHUD(false))
            }
        }
        offset += standardPadding
        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            this.mc.displayGuiScreen(GuiStats(this, this.mc.thePlayer.getStatFileWriter()))
        }
        offset += standardPadding
        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            this.mc.displayGuiScreen(GuiAchievements(this, this.mc.thePlayer.getStatFileWriter()))
        }
        offset += standardPadding
        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            mc.displayGuiScreen(Shindo.Companion.getInstance().getModMenu())
        }
        offset += standardPadding
        if (MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + offset).toDouble(), width.toDouble(), 22.0)) {
            val flag = this.mc.isIntegratedServerRunning()
            this.mc.theWorld.sendQuittingDisconnectingPacket()
            this.mc.loadWorld(null)

            if (flag) {
                this.mc.displayGuiScreen(GuiMainMenu())
            } else {
                this.mc.displayGuiScreen(GuiMultiplayer(GuiMainMenu()))
            }
        }
        if (!MouseUtils.isInside(mouseX, mouseY, x.toDouble(), (y + standardPadding).toDouble(), width.toDouble(), (offset - standardPadding + 22).toDouble())) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }
}