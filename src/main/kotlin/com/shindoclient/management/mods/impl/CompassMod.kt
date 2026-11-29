package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import net.minecraft.util.MathHelper
import com.shindoclient.management.mods.settings.impl.NumberSetting
import com.shindoclient.management.mods.settings.impl.ComboSetting
import com.shindoclient.management.nanovg.font.Icons
import org.lwjgl.nanovg.NanoVG
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.utils.buffer.ScreenStencil
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import com.shindoclient.management.mods.settings.impl.combo.Option
import java.awt.Color
import java.util.ArrayList
import java.util.Arrays

class CompassMod : SimpleHUDMod(Icons.COMPASS_NORTHWEST_24, TranslateText.COMPASS, TranslateText.COMPASS_DESCRIPTION, "", false) {
    private val stencil = ScreenStencil()

    private val designSetting = ComboSetting(TranslateText.DESIGN, this, TranslateText.SIMPLE, ArrayList<Option?>(Arrays.asList<Option?>(
        Option(TranslateText.SIMPLE), Option(TranslateText.FANCY))))
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)
    private val widthSetting = NumberSetting(TranslateText.WIDTH, this, 180.0, 50.0, 450.0, true)

    @EventTarget fun onRenderNVG(event: EventNVG?) {
        val design = designSetting.getOption()
        if (design.getTranslate() == TranslateText.SIMPLE) {
            this.draw()
        } else {
            this.drawBackground(widthSetting.getValueInt().toFloat(), 29f)
        }
    }

    @EventTarget fun onRender2D(event: EventRender2D?) {
        val design = designSetting.getOption()

        if (design.getTranslate() == TranslateText.FANCY) {
            stencil.wrap(Runnable { this.drawNanoVG() }, this.getX().toFloat(), this.getY().toFloat(), this.getWidth().toFloat(), this.getHeight()
                .toFloat(), 6 * this.getScale())
        }
    }

    private fun drawNanoVG() {
        var angle = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        var angle2 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        var angle3 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        var angle4 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        var angle5 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        var angle6 = MathHelper.wrapAngleTo180_float(mc.thePlayer.rotationYaw).toInt() * -1 - 360
        val width = widthSetting.getValueInt()

        this.renderMarker(this.getX() + ((width / 2) * this.getScale()), this.getY() + (2.5f * this.getScale()), this.getFontColor())

        for (i in 0..2) {
            run {
                var d = 0.0
                while (d <= 1.5) {
                    var s = "W"

                    if (d == 0.0) {
                        s = "S"
                    }

                    if (d == 1.0) {
                        s = "N"
                    }

                    if (d == 1.5) {
                        s = "E"
                    }

                    this.drawRect((width / 2) + angle - 2f, 8f, 0.8f, 9f)

                    this.drawRect((width / 2) + angle + 12f, 8f, 0.8f, 6f)
                    this.drawRect((width / 2) + angle + 26f, 8f, 0.8f, 6f)

                    this.drawRect((width / 2) + angle - 16f, 8f, 0.8f, 6f)
                    this.drawRect((width / 2) + angle - 30f, 8f, 0.8f, 6f)

                    this.drawCenteredText(s, (width / 2) + angle - 1.5f, 19 + 4.25f, 8.5f, getHudFont(2))

                    angle += 90
                    d += 0.5
                }
            }

            run {
                var d = 0.0
                while (d <= 1.5) {
                    var s = "NW"

                    if (d == 0.0) {
                        s = "SW"
                    }

                    if (d == 1.0) {
                        s = "NE"
                    }

                    if (d == 1.5) {
                        s = "SE"
                    }


                    this.drawCenteredText(s, (width / 2) + angle2 + 43f, 8.5f + 3.4f, 6.8f, getHudFont(1))

                    angle2 += 90
                    d += 0.5
                }
            }

            run {
                var d = 0.0
                while (d <= 1.5) {
                    var s = "105"

                    if (d == 0.0) {
                        s = "15"
                    }

                    if (d == 1.0) {
                        s = "195"
                    }

                    if (d == 1.5) {
                        s = "285"
                    }

                    this.drawCenteredText(s, (width / 2) + angle3 + 13f, 17 + 2.7f, 5.4f, getHudFont(1))

                    angle3 += 90
                    d += 0.5
                }
            }

            run {
                var d = 0.0
                while (d <= 1.5) {
                    var s = "120"

                    if (d == 0.0) {
                        s = "30"
                    }

                    if (d == 1.0) {
                        s = "210"
                    }

                    if (d == 1.5) {
                        s = "300"
                    }

                    this.drawCenteredText(s, (width / 2) + angle4 + 27f, 17 + 2.7f, 5.4f, getHudFont(1))

                    angle4 += 90
                    d += 0.5
                }
            }

            run {
                var d = 0.0
                while (d <= 1.5) {
                    var s = "150"

                    if (d == 0.0) {
                        s = "60"
                    }

                    if (d == 1.0) {
                        s = "240"
                    }

                    if (d == 1.5) {
                        s = "300"
                    }

                    this.drawCenteredText(s, (width / 2) + angle5 + 60.5f, 17 + 2.7f, 5.4f, getHudFont(1))

                    angle5 += 90
                    d += 0.5
                }
            }

            var d = 0.0
            while (d <= 1.5) {
                var s = "165"

                if (d == 0.0) {
                    s = "70"
                }

                if (d == 1.0) {
                    s = "255"
                }

                if (d == 1.5) {
                    s = "345"
                }

                this.drawCenteredText(s, (width / 2) + angle6 + 74.5f, 17 + 2.7f, 5.4f, getHudFont(1))

                angle6 += 90
                d += 0.5
            }
        }

        this.setWidth(width)
        this.setHeight(29)
    }

    private fun renderMarker(x: Float, y: Float, color: Color) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()
        val vg = nvg.getContext()
        val nvgColor = nvg.getColor(color)
        val scale = this.getScale()

        NanoVG.nvgBeginPath(vg)
        NanoVG.nvgMoveTo(vg, x, y + (4 * scale))
        NanoVG.nvgLineTo(vg, x + (4 * scale), y)
        NanoVG.nvgLineTo(vg, x - (4 * scale), y)
        NanoVG.nvgClosePath(vg)

        NanoVG.nvgFillColor(vg, nvgColor)
        NanoVG.nvgFill(vg)
    }

    override fun getText(): String {
        val s = "Direction: "
        var rotation = ((mc.thePlayer.rotationYawHead - 90) % 360).toDouble()

        if (rotation < 0) {
            rotation += 360.0
        }

        if (0 <= rotation && rotation < 22.5) {
            return s + "W"
        } else if (22.5 <= rotation && rotation < 67.5) {
            return s + "NW"
        } else if (67.5 <= rotation && rotation < 112.5) {
            return s + "N"
        } else if (112.5 <= rotation && rotation < 157.5) {
            return s + "NE"
        } else if (157.5 <= rotation && rotation < 202.5) {
            return s + "E"
        } else if (202.5 <= rotation && rotation < 247.5) {
            return s + "SE"
        } else if (247.5 <= rotation && rotation < 292.5) {
            return s + "S"
        } else if (292.5 <= rotation && rotation < 337.5) {
            return s + "SW"
        } else if (337.5 <= rotation && rotation < 360.0) {
            return s + "W"
        }

        return s + "Error"
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.COMPASS else null
    }
}
