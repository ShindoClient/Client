package com.shindoclient.management.mods.impl

import com.shindoclient.animation.simple.SimpleAnimation
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.HUDMod
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import org.lwjgl.input.Keyboard
import java.awt.Color

class KeystrokesMod : HUDMod(Icons.KEYBOARD_24, TranslateText.KEYSTROKES, TranslateText.KEYSTROKES_DESCRIPTION, "", false) {
    private val spaceSetting = BooleanSetting(TranslateText.SPACE, this, true)
    private val unmarkedSetting = BooleanSetting(TranslateText.UNMARKED, this, false)

    private val animations = arrayOfNulls<SimpleAnimation>(5)

    init {
        for (i in 0..4) {
            animations[i] = SimpleAnimation()
        }
    }

    @EventTarget fun onRender2D(event: EventNVG?) {
        val openGui = mc.currentScreen != null

        animations[0]!!.setAnimation(if (!openGui && Keyboard.isKeyDown(mc.gameSettings.keyBindForward.getKeyCode())) 1.0f else 0.0f, 16.0)
        animations[1]!!.setAnimation(if (!openGui && Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode())) 1.0f else 0.0f, 16.0)
        animations[2]!!.setAnimation(if (!openGui && Keyboard.isKeyDown(mc.gameSettings.keyBindBack.getKeyCode())) 1.0f else 0.0f, 16.0)
        animations[3]!!.setAnimation(if (!openGui && Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode())) 1.0f else 0.0f, 16.0)
        animations[4]!!.setAnimation(if (!openGui && Keyboard.isKeyDown(mc.gameSettings.keyBindJump.getKeyCode())) 1.0f else 0.0f, 16.0)


        // W
        this.drawBackground(32f, 0f, 28f, 28f)


        // A
        this.drawBackground(0f, 32f, 28f, 28f)


        // S
        this.drawBackground(32f, 32f, 28f, 28f)


        // D
        this.drawBackground(64f, 32f, 28f, 28f)

        // W
        this.save()
        this.scale(32f, 0f, 28f, 28f, animations[0]!!.getValue())
        this.drawHighlight(32f, 0f, 28f, 28f, 6f, this.getFontColor((120 * animations[0]!!.getValue()).toInt()))
        this.restore()


        // A
        this.save()
        this.scale(0f, 32f, 28f, 28f, animations[1]!!.getValue())
        this.drawHighlight(0f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[1]!!.getValue()).toInt()))
        this.restore()


        // S
        this.save()
        this.scale(32f, 32f, 28f, 28f, animations[2]!!.getValue())
        this.drawHighlight(32f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[2]!!.getValue()).toInt()))
        this.restore()


        // D
        this.save()
        this.scale(64f, 32f, 28f, 28f, animations[3]!!.getValue())
        this.drawHighlight(64f, 32f, 28f, 28f, 6f, this.getFontColor((120 * animations[3]!!.getValue()).toInt()))
        this.restore()

        if (!unmarkedSetting.isToggled()) {
            this.drawCenteredText(Keyboard.getKeyName(mc.gameSettings.keyBindForward.getKeyCode()), (32 + (28 / 2)).toFloat(), ((28 / 2) + 1).toFloat(), 12f, getHudFont(1))
            this.drawCenteredText(Keyboard.getKeyName(mc.gameSettings.keyBindLeft.getKeyCode()), (0 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
            this.drawCenteredText(Keyboard.getKeyName(mc.gameSettings.keyBindBack.getKeyCode()), (32 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
            this.drawCenteredText(Keyboard.getKeyName(mc.gameSettings.keyBindRight.getKeyCode()), (64 + (28 / 2)).toFloat(), (32 + (28 / 2) + 1).toFloat(), 12f, getHudFont(1))
        }

        if (spaceSetting.isToggled()) {
            this.drawBackground(0f, 64f, ((28 * 3) + 8).toFloat(), 22f)

            this.save()
            this.scale(0f, 64f, ((28 * 3) + 8).toFloat(), 22f, animations[4]!!.getValue())
            this.drawHighlight(0f, 64f, ((28 * 3) + 8).toFloat(), 22f, 6f, this.getFontColor((120 * animations[4]!!.getValue()).toInt()))
            this.restore()

            if (!unmarkedSetting.isToggled()) {
                this.drawRoundedRect(10f, 74f, ((26 * 3) - 6).toFloat(), 2f, 1f)
            }
        }

        this.setWidth(28 * 3 + 8)
        this.setHeight(if (spaceSetting.isToggled()) 64 + 22 else 32 + 28)
    }

    private fun drawHighlight(addX: Float, addY: Float, width: Float, height: Float, radius: Float, color: Color?) {
        val rect = InternalSettingsMod.Companion.getInstance().getModThemeSetting().getOption().getTranslate() == TranslateText.RECT
        if (!rect) this.drawRoundedRect(addX, addY, width, height, radius, color) else this.drawRect(addX, addY, width, height, color)
    }
}
