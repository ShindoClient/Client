package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import eu.shoroa.contrib.render.Blur
import com.shindoclient.utils.mouse.Scroll
import com.shindoclient.ui.comp.impl.field.CompTextBox
import net.minecraft.client.gui.GuiScreen
import com.shindoclient.utils.buffer.ScreenAnimation
import com.shindoclient.management.waypoint.Waypoint
import com.shindoclient.animation.normal.Direction
import com.shindoclient.management.color.palette.ColorType
import org.lwjgl.input.Keyboard
import java.awt.Color
import java.util.ArrayList
import kotlin.math.max
import kotlin.math.min

class GuiWaypoint : GuiScreen() {
    private var introAnimation: Animation? = null
    private val screenAnimation = ScreenAnimation()

    var sr: ScaledResolution? = null

    private var x = 0
    private var y = 0
    private var width = 0
    private var height = 0
    private val textBox = CompTextBox()
    var noColour: Color = Color(0, 0, 0, 0)
    private val scroll = Scroll()

    var waypointCount: Int = 0

    private var removeWaypoint: Waypoint? = null

    private val colors = ArrayList<Color>()

    init {
        colors.add(Color.RED)
        colors.add(Color.GREEN)
        colors.add(Color.BLUE)
        colors.add(Color.ORANGE)
        colors.add(Color.YELLOW)
        colors.add(Color.MAGENTA)
        colors.add(Color.PINK)
        colors.add(Color.GRAY)
        colors.add(Color.DARK_GRAY)
    }

    private var currentColor: Color = Color.RED

    override fun initGui() {
        sr = ScaledResolution(mc)

        val addX = 160
        val addY = 80

        x = (sr!!.getScaledWidth() / 2) - addX
        y = (sr!!.getScaledHeight() / 2) - addY
        width = addX * 2
        height = addY * 2

        introAnimation = EaseBackIn(320, 1.0, 2.0f)
        introAnimation!!.setDirection(Direction.FORWARDS)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        screenAnimation.wrap(Runnable { drawNanoVG(mouseX, mouseY, partialTicks) }, x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 2 - introAnimation!!.getValueFloat(), min(introAnimation!!.getValueFloat(), 1f), false)
    }

    private fun drawNanoVG(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val waypointManager = instance.getWaypointManager()
        val colorManager = instance.getColorManager()
        val palette = colorManager.getPalette()

        Blur.drawScreen(nvg, sr, introAnimation!!.getValueFloat() * 5)

        var offsetX = 0
        var offsetY = 0
        var index = 0

        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            mc.displayGuiScreen(null)
        }

        nvg.drawShadow(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 10f)
        nvg.drawRoundedRect(x.toFloat(), y.toFloat(), width.toFloat(), height.toFloat(), 10f, palette.getBackgroundColor(ColorType.NORMAL))

        // scrollable waypoint bs
        nvg.save()
        nvg.scissor((x + 10).toFloat(), (y + 16).toFloat(), 170f, (height - 16).toFloat())
        nvg.translate(0f, scroll.getValue())
        for (waypoint in waypointManager.getWaypoints()) {
            if (waypoint.getWorld() == waypointManager.getWorld()) {
                nvg.drawRoundedRect((x + 10).toFloat(), (y + 25 + offsetY).toFloat(), 170f, 28f, 6f, palette.getBackgroundColor(ColorType.DARK))
                nvg.drawRoundedRect((x + 16).toFloat(), (y + 4 + offsetY + 26).toFloat(), 18f, 18f, 4f, waypoint.getColor())
                nvg.drawText(waypoint.getName(), (x + 40).toFloat(), y + 35.5f + offsetY, palette.getFontColor(ColorType.DARK), 9.5f, Fonts.REGULAR)

                nvg.drawText(LegacyIcon.TRASH, (x + 162).toFloat(), (y + 34 + offsetY).toFloat(), palette.getMaterialRed(), 11f, Fonts.LEGACYICON)

                offsetY += 38
                index++
            }
        }

        waypointCount = index

        nvg.restore()

        // gradient overlay to make the scissoring less aids
        nvg.drawVerticalGradientRect((x + 10).toFloat(), (y + 16).toFloat(), 170f, 12f, palette.getBackgroundColor(ColorType.NORMAL), noColour) //top
        nvg.drawVerticalGradientRect((x + 10).toFloat(), (y + height - 8).toFloat(), 170f, 8f, noColour, palette.getBackgroundColor(ColorType.NORMAL)) // bottom

        // header
        nvg.drawText("Waypoint", (x + 8).toFloat(), (y + 8).toFloat(), palette.getFontColor(ColorType.DARK), 13f, Fonts.MEDIUM)
        nvg.drawText(waypointCount.toString() + " waypoints", x + width - 8 - nvg.getTextWidth(waypointCount.toString() + " waypoints", 8f, Fonts.MEDIUM), (y + 10).toFloat(), palette.getFontColor(ColorType.NORMAL), 8f, Fonts.MEDIUM)

        // scroll
        if (MouseUtils.isInside(mouseX, mouseY, (x + 10).toDouble(), (y + 24).toDouble(), 170.0, (height - 36).toDouble())) scroll.onScroll()
        scroll.onAnimation()
        scroll.setMaxScroll(max(0, (index * 38) - (height - 45)).toFloat())

        // add items
        nvg.drawRoundedRect((x + width - 130).toFloat(), (y + 25).toFloat(), 120f, (height - 35).toFloat(), 6f, palette.getBackgroundColor(ColorType.DARK))
        nvg.drawCenteredText("Create a waypoint", (x + width - 130 + (120 / 2)).toFloat(), (y + 25 + 12).toFloat(), palette.getFontColor(ColorType.DARK), 10.5f, Fonts.MEDIUM)

        textBox.setDefaultText("Name")
        textBox.setPosition((x + width - 120).toFloat(), (y + 25 + 24).toFloat(), 100f, 18f)
        textBox.draw(mouseX, mouseY, partialTicks)

        offsetX = 0
        offsetY = 0
        index = 0

        for (c in colors) {
            nvg.drawRoundedRect((x + width - 120 + offsetX).toFloat(), (y + 74 + offsetY).toFloat(), 13f, 13f, 2f, c)

            if (currentColor == c) {
                nvg.drawText(LegacyIcon.CHECK, (x + width - 118 + offsetX).toFloat(), y + 76.5f + offsetY, Color.WHITE, 9f, Fonts.LEGACYICON)
            }

            offsetX += 17
            index++

            if (index % 6 == 0) {
                offsetY += 17
                offsetX = 0
            }
        }

        nvg.drawRoundedRect((x + width - 85).toFloat(), (y + height - 34).toFloat(), 65f, 18f, 6f, palette.getBackgroundColor(ColorType.NORMAL))
        nvg.drawCenteredText("Save", (x + width - 85 + (65 / 2)).toFloat(), (y + height - 25).toFloat(), palette.getFontColor(ColorType.DARK), 9f, Fonts.REGULAR)

        if (removeWaypoint != null) {
            waypointManager.getWaypoints().remove(removeWaypoint)
            removeWaypoint = null
            waypointManager.save()
        }
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        val instance: Shindo = Shindo.Companion.getInstance()
        val waypointManager = instance.getWaypointManager()

        var offsetX = 0
        var offsetY = 0
        var index = 0
        val scrollY = scroll.getValue()

        for (waypoint in waypointManager.getWaypoints()) {
            if (waypoint.getWorld() == waypointManager.getWorld()) {
                if (MouseUtils.isInside(mouseX, mouseY, (x + 160).toDouble(), (y + 31 + offsetY + scrollY).toDouble(), 16.0, 16.0) && mouseButton == 0) {
                    removeWaypoint = waypoint
                }

                offsetY += 38
                index++
            }
        }

        offsetX = 0
        offsetY = 0
        index = 0

        for (c in colors) {
            if (MouseUtils.isInside(mouseX, mouseY, (x + width - 120 + offsetX).toDouble(), (y + 74 + offsetY).toDouble(), 13.0, 13.0) && mouseButton == 0) {
                currentColor = c
            }

            offsetX += 17
            index++

            if (index % 6 == 0) {
                offsetY += 17
                offsetX = 0
            }
        }

        if (MouseUtils.isInside(mouseX, mouseY, (x + width - 85).toDouble(), (y + height - 34).toDouble(), 65.0, 18.0) && mouseButton == 0 && !textBox.getText()
                .isEmpty()
        ) {
            waypointManager.addWaypoint(textBox.getText(), mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, currentColor)
            textBox.setText("")
            waypointManager.save()
        }

        textBox.mouseClicked(mouseX, mouseY, mouseButton)

        if (!MouseUtils.isInside(mouseX, mouseY, x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble())) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            introAnimation!!.setDirection(Direction.BACKWARDS)
        }

        textBox.keyTyped(typedChar, keyCode)
    }

    override fun doesGuiPauseGame(): Boolean {
        return false
    }
}
