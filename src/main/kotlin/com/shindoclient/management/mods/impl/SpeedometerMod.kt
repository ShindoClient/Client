package com.shindoclient.management.mods.impl

import com.shindoclient.Shindo
import com.shindoclient.management.nanovg.NanoVGManager
import com.shindoclient.management.nanovg.font.LegacyIcon
import com.shindoclient.management.language.TranslateText
import com.shindoclient.utils.ColorUtils
import com.shindoclient.management.nanovg.font.Icons
import net.minecraft.client.renderer.GlStateManager
import org.lwjgl.opengl.GL11
import com.shindoclient.events.impl.EventRender2D
import com.shindoclient.utils.GlUtils
import com.shindoclient.utils.PlayerUtils
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import java.text.DecimalFormat

class SpeedometerMod : SimpleHUDMod(Icons.TOP_SPEED_24, TranslateText.SPEEDOMETER, TranslateText.SPEEDOMETER_DESCRIPTION, "", false) {
    private val iconSetting = BooleanSetting(TranslateText.ICON, this, true)
    private val graphSetting = BooleanSetting(TranslateText.GRAPH, this, true)

    private val speedCount = 200
    private val speeds = DoubleArray(speedCount)
    private var lastUpdate: Long = 0
    private val speedFormat = DecimalFormat("0.00")

    @EventTarget fun onRender2D(event: EventRender2D?) {
        val nvg: NanoVGManager = Shindo.Companion.getInstance().getNanoVGManager()

        if (graphSetting.isToggled()) {
            nvg.setupAndDraw(Runnable { drawNanoVG() })

            GlUtils.startTranslate((this.getX() - 3).toFloat(), this.getY().toFloat())

            GL11.glLineWidth(1.5f)
            if (!mc.isGamePaused() && (lastUpdate == -1L || (System.currentTimeMillis() - lastUpdate) > 30)) {
                addSpeed((PlayerUtils.getSpeed() / 5).toDouble())
                lastUpdate = System.currentTimeMillis()
            }

            GlStateManager.enableBlend()
            GL11.glDisable(GL11.GL_TEXTURE_2D)
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
            GL11.glEnable(GL11.GL_LINE_SMOOTH)
            GL11.glShadeModel(GL11.GL_SMOOTH)

            GL11.glBegin(GL11.GL_LINE_STRIP)

            ColorUtils.setColor(this.getFontColor().getRGB())

            for (i in 0..<speedCount) {
                GL11.glVertex2d((this.getWidth() + 1) * i / speedCount.toDouble() + 3,
                    this.getHeight() - (speeds[i] * (16)) - 10)
            }

            GL11.glEnd()
            GL11.glEnable(GL11.GL_TEXTURE_2D)
            GL11.glDisable(GL11.GL_LINE_SMOOTH)
            ColorUtils.resetColor()

            GlUtils.stopTranslate()

            this.setWidth(155)
            this.setHeight(100)
        } else {
            this.draw()
        }
    }

    private fun drawNanoVG() {
        this.drawBackground(155f, 100f)
        this.drawRect(0f, 17.5f, 155f, 1f)
        this.drawText("Speed: " + speedFormat.format(PlayerUtils.getSpeed().toDouble()) + " m/s", 5.5f, 6f, 10.5f, getHudFont(2))
    }

    override fun getText(): String {
        return "Speed: " + speedFormat.format(PlayerUtils.getSpeed().toDouble()) + " m/s"
    }

    override fun getIcon(): String? {
        return if (iconSetting.isToggled()) LegacyIcon.ACTIVITY else null
    }

    private fun addSpeed(speed: Double) {
        var speed = speed
        if (speed > 3.8) {
            speed = 3.8
        }

        System.arraycopy(speeds, 1, speeds, 0, speedCount - 1)
        speeds[speedCount - 1] = speed
    }
}
