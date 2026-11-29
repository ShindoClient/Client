package com.shindoclient.gui

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.font.Fonts
import com.shindoclient.utils.mouse.MouseUtils
import net.minecraft.client.gui.ScaledResolution
import com.shindoclient.animation.normal.Animation
import com.shindoclient.animation.normal.easing.EaseBackIn
import com.shindoclient.management.mods.impl.InternalSettingsMod
import eu.shoroa.contrib.render.Blur
import net.minecraft.client.gui.GuiScreen
import com.shindoclient.events.impl.EventRenderNotification
import org.lwjgl.nanovg.NanoVG
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.animation.normal.Direction
import com.shindoclient.management.color.palette.ColorType
import com.shindoclient.utils.MathUtils
import org.lwjgl.input.Keyboard
import org.lwjgl.input.Mouse
import java.awt.Color
import java.io.IOException
import java.util.ArrayList
import java.util.Collections
import kotlin.math.max
import kotlin.math.min

class GuiEditHUD(private val fromModMenu: Boolean) : GuiScreen() {
    private var introAnimation: Animation? = null
    private var snapping = false
    private var canSnap = false
    private val mods: ArrayList<HUDMod>
    var localMouseX: Int = -1
    var localMouseY: Int = -1

    init {
        this.mods = Shindo.Companion.getInstance().getModManager().getHudMods()
        Collections.reverse(mods)
    }

    override fun initGui() {
        for (m in mods) {
            m.setDragging(false)
            m.getAnimation().setValue(0.0f)
        }

        introAnimation = EaseBackIn(500, 1.0, 0f)
        introAnimation!!.setDirection(Direction.FORWARDS)
    }

    override fun drawScreen(mouseX: Int, mouseY: Int, partialTicks: Float) {
        val sr = ScaledResolution(mc)
        val instance: Shindo = Shindo.Companion.getInstance()
        val nvg = instance.getNanoVGManager()
        val palette = instance.getColorManager().getPalette()
        val shift = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)
        localMouseX = mouseX
        localMouseY = mouseY

        snapping = false

        if (introAnimation!!.isDone(Direction.BACKWARDS)) {
            mc.displayGuiScreen(null)
        }

        Blur.drawScreen(nvg, sr, introAnimation!!.getValueFloat() * 5)

        nvg.setupAndDraw(Runnable {
            nvg.save()
            NanoVG.nvgGlobalAlpha(nvg.getContext(), introAnimation!!.getValue().toFloat())
            if (InternalSettingsMod.Companion.getInstance().getBlurSetting().isToggled()) {
                Blur.drawBlur(Runnable { nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight().toFloat(), Color.WHITE) })
            }
            nvg.restore()
            nvg.drawRect(0f, 0f, sr.getScaledWidth().toFloat(), sr.getScaledHeight().toFloat(), Color(0, 0, 0, (introAnimation!!.getValue() * 100).toInt()))
            val halfScreenWidth = sr.getScaledWidth() / 2
            val halfScreenHeight = sr.getScaledHeight() / 2

            // guide lines
            nvg.drawRect(0f, halfScreenHeight.toFloat(), sr.getScaledWidth().toFloat(), 0.5f, palette.getBackgroundColor(ColorType.DARK))
            nvg.drawRect(halfScreenWidth.toFloat(), 0f, 0.5f, sr.getScaledHeight().toFloat(), palette.getBackgroundColor(ColorType.DARK))
            // todo add more splashers
            nvg.drawCenteredText("You can resize elements by scrolling over them. Use shift for more control.", sr.getScaledWidth() / 2f, (sr.getScaledHeight() - 24).toFloat(), Color(255, 255, 255, 200), 8f, Fonts.REGULAR)

            for (m in mods) {
                if (m.isToggled() && !m.isHide()) {
                    val isInside = MouseUtils.isInside(mouseX, mouseY, m.getX().toDouble(), m.getY().toDouble(), m.getWidth().toDouble(), m.getHeight()
                        .toDouble()) && mods.stream().filter { m2: HUDMod? ->
                        m2!!.isToggled() &&
                                MouseUtils.isInside(mouseX, mouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth().toDouble(), m2.getHeight()
                                    .toDouble())
                    }.findFirst().get() == m

                    if (isInside) {
                        val dWheel = Mouse.getDWheel()

                        if (dWheel != 0) {
                            val scaleChange = if (shift) 0.02f else 0.1f

                            var newScale = m.getScale()

                            if (dWheel > 0) {
                                newScale += scaleChange
                            }

                            if (dWheel < 0) {
                                newScale -= scaleChange
                            }

                            val roundedScale = Math.round(newScale * 100.0f) / 100.0f

                            m.setScale(roundedScale)
                        }
                    }
                    if (shift) canSnap = false
                    m.getAnimation().setAnimation(if (isInside) 1.0f else 0.0f, 14.0)

                    if (m.isDragging()) {
                        m.setX(mouseX + m.getDraggingX())
                        m.setY(mouseY + m.getDraggingY())
                    }

                    val modX = m.getX()
                    val modY = m.getY()
                    val modWidth = m.getWidth()
                    val modHeight = m.getHeight()

                    val snapRange = 5

                    m.setX(max(0, min(modX, sr.getScaledWidth() - modWidth)))
                    m.setY(max(0, min(modY, sr.getScaledHeight() - modHeight)))

                    if (canSnap) {
                        if (MathUtils.isInRange(modX + (modWidth / 2f), (halfScreenWidth - snapRange).toFloat(), (halfScreenWidth + snapRange).toFloat())) {
                            m.setX(halfScreenWidth - (modWidth / 2))
                        }

                        if (MathUtils.isInRange(modY + (modHeight / 2f), (halfScreenHeight - snapRange).toFloat(), (halfScreenHeight + snapRange).toFloat())) {
                            m.setY(halfScreenHeight - (modHeight / 2))
                        }
                    }

                    for (m2 in instance.getModManager().getHudMods()) {
                        if (m2.isToggled() && m.isDragging() && (m2 != m) && !snapping && canSnap) {
                            val mod2X = m2.getX()
                            val mod2Y = m2.getY()
                            val mod2Width = m2.getWidth()
                            val mod2Height = m2.getHeight()

                            if (MathUtils.isInRange(mod2X.toFloat(), (modX - snapRange).toFloat(), (modX + snapRange).toFloat())) {
                                nvg.drawRect(mod2X.toFloat(), 0f, 0.5f, sr.getScaledHeight().toFloat(), Color(217, 60, 255))
                                snapping = true
                                m.setX(mod2X)
                            }

                            if (MathUtils.isInRange(mod2Y.toFloat(), (modY - snapRange).toFloat(), (modY + snapRange).toFloat())) {
                                nvg.drawRect(0f, mod2Y.toFloat(), sr.getScaledWidth().toFloat(), 0.5f, Color(217, 60, 255))
                                snapping = true
                                m.setY(mod2Y)
                            }

                            if (MathUtils.isInRange((mod2X + mod2Width).toFloat(), (modX - snapRange).toFloat(), (modX + snapRange).toFloat())) {
                                nvg.drawRect((mod2X + mod2Width).toFloat(), 0f, 0.5f, sr.getScaledHeight().toFloat(), Color(217, 60, 255))
                                snapping = true
                                m.setX(mod2X + mod2Width)
                            }

                            if (MathUtils.isInRange((mod2Y + mod2Height).toFloat(), (modY - snapRange).toFloat(), (modY + snapRange).toFloat())) {
                                nvg.drawRect(0f, (mod2Y + mod2Height).toFloat(), sr.getScaledWidth().toFloat(), 0.5f, Color(217, 60, 255))
                                snapping = true
                                m.setY(mod2Y + mod2Height)
                            }

                            if (MathUtils.isInRange(mod2X.toFloat(), (modX + modWidth - snapRange).toFloat(), (modX + modWidth + snapRange).toFloat())) {
                                nvg.drawRect(mod2X.toFloat(), 0f, 0.5f, sr.getScaledHeight().toFloat(), Color(217, 60, 255))
                                snapping = true
                                m.setX(mod2X - modWidth)
                            }

                            if (MathUtils.isInRange(mod2Y.toFloat(), (modY + modHeight - snapRange).toFloat(), (modY + modHeight + snapRange).toFloat())) {
                                nvg.drawRect(0f, mod2Y.toFloat(), sr.getScaledWidth().toFloat(), 0.5f, Color(217, 60, 255))
                                snapping = true
                                m.setY(mod2Y - modHeight)
                            }

                            if (MathUtils.isInRange((mod2X + mod2Width).toFloat(), (modX + modWidth - snapRange).toFloat(), (modX + modWidth + snapRange).toFloat())) {
                                nvg.drawRect((mod2X + mod2Width).toFloat(), 0f, 0.5f, sr.getScaledHeight().toFloat(), Color(217, 60, 255))
                                snapping = true
                                m.setX(mod2X + mod2Width - modWidth)
                            }

                            if (MathUtils.isInRange((mod2Y + mod2Height).toFloat(), (modY + modHeight - snapRange).toFloat(), (modY + modHeight + snapRange).toFloat())) {
                                nvg.drawRect(0f, (mod2Y + mod2Height).toFloat(), sr.getScaledWidth().toFloat(), 0.5f, Color(217, 60, 255))
                                snapping = true
                                m.setY(mod2Y + mod2Height - modHeight)
                            }
                        }
                    }
                }

                nvg.drawOutlineRoundedRect((m.getX() - 2).toFloat(), (m.getY() - 2).toFloat(), (m.getWidth() + 4).toFloat(), (m.getHeight() + 4).toFloat(), 6.5f * m.getScale(), 2f, palette.getBackgroundColor(ColorType.DARK, (m.getAnimation()
                    .getValue() * 255).toInt()))
            }
            EventNVG(partialTicks).call()
        })

        EventRender2D(partialTicks).call()
        EventRenderNotification().call()
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, mouseButton: Int) {
        for (m in mods) {
            if (m.isToggled() && !m.isHide()) {
                val isInside = MouseUtils.isInside(mouseX, mouseY, m.getX().toDouble(), m.getY().toDouble(), m.getWidth().toDouble(), m.getHeight()
                    .toDouble()) && mods.stream().filter { m2: HUDMod? ->
                    m2!!.isToggled() &&
                            MouseUtils.isInside(mouseX, mouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth().toDouble(), m2.getHeight()
                                .toDouble())
                }.findFirst().get() == m

                if (mouseButton == 0) {
                    canSnap = true
                }

                // right click to remove
                if (mouseButton == 1) {
                    if (isInside) {
                        m.toggle()
                        initGui()
                        return
                    }
                }
                // middle click resets scale
                if (mouseButton == 2 && isInside) {
                    m.setScale(1.0f)
                }

                if (isInside) {
                    m.setDragging(true)
                    m.setDraggingX(m.getX() - mouseX)
                    m.setDraggingY(m.getY() - mouseY)
                }
            }
        }

        super.drawScreen(mouseX, mouseY, mouseButton.toFloat())
    }

    public override fun mouseReleased(mouseX: Int, mouseY: Int, mouseButton: Int) {
        for (m in mods) {
            m.setDragging(false)
        }

        try {
            super.mouseClicked(mouseX, mouseY, mouseButton)
        } catch (e: IOException) {
        }
    }

    public override fun keyTyped(typedChar: Char, keyCode: Int) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (fromModMenu) {
                mc.displayGuiScreen(Shindo.Companion.getInstance().getModMenu())
            } else {
                introAnimation!!.setDirection(Direction.BACKWARDS)
            }
        }
        for (m in mods) {
            if (m.isToggled() && !m.isHide()) {
                val isInside = MouseUtils.isInside(localMouseX, localMouseY, m.getX().toDouble(), m.getY().toDouble(), m.getWidth().toDouble(), m.getHeight()
                    .toDouble()) && mods.stream().filter { m2: HUDMod? ->
                    m2!!.isToggled() &&
                            MouseUtils.isInside(localMouseX, localMouseY, m2.getX().toDouble(), m2.getY().toDouble(), m2.getWidth()
                                .toDouble(), m2.getHeight().toDouble())
                }.findFirst().get() == m

                // backspace to remove
                if (keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
                    if (isInside) {
                        m.toggle()
                        initGui()
                        return
                    }
                }
            }
        }
    }

    override fun doesGuiPauseGame(): Boolean {
        return false
    }
}
