package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.events.impl.EventNVG
import com.shindoclient.events.impl.EventTick
import com.shindoclient.management.mods.SimpleHUDMod
import com.shindoclient.events.impl.EventUpdate
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.settings.impl.BooleanSetting
import net.minecraft.client.settings.KeyBinding
import org.lwjgl.input.Keyboard

class ToggleSprintMod : SimpleHUDMod(Icons.PERSON_ARROW_RIGHT_24, TranslateText.TOGGLE_SPRINT, TranslateText.TOGGLE_SPRINT_DESCRIPTION, "", false) {
    private val hudSetting = BooleanSetting(TranslateText.HUD, this, true)
    private val alwaysSetting = BooleanSetting(TranslateText.ALWAYS, this, false)

    private var startTime: Long = 0
    private var wasDown = false

    private var state: State? = null

    override fun setup() {
        state = State.WALK
    }

    @EventTarget fun onRender2D(event: EventNVG?) {
        if (hudSetting.isToggled()) {
            this.draw()
        }

        this.setDraggable(hudSetting.isToggled())
    }

    @EventTarget fun onUpdate(event: EventUpdate?) {
        KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), state == State.HELD || state == State.TOGGLED || alwaysSetting.isToggled())
    }

    @EventTarget fun onTick(event: EventTick?) {
        val down = Keyboard.isKeyDown(mc.gameSettings.keyBindSprint.getKeyCode())

        if (alwaysSetting.isToggled() || mc.currentScreen != null) {
            return
        }

        if (down) {
            if (!wasDown) {
                startTime = System.currentTimeMillis()

                if (state == State.TOGGLED) {
                    state = State.HELD
                } else {
                    state = State.TOGGLED
                }
            } else if ((System.currentTimeMillis() - startTime) > 250) {
                state = State.HELD
            }
        } else if (state == State.HELD && mc.thePlayer.isSprinting()) {
            state = State.VANILLA
        } else if ((state == State.VANILLA || state == State.HELD) && !mc.thePlayer.isSprinting()) {
            state = State.WALK
        }

        wasDown = down
    }

    override fun getText(): String {
        val prefix = "Sprinting"

        if (alwaysSetting.isToggled()) {
            return prefix + " (Always)"
        }

        if (state == State.WALK) {
            return "Walking"
        }

        return prefix + " (" + state.name + ")"
    }

    private enum class State(private val name: String) {
        WALK("Walking"), VANILLA("Vanilla"), HELD("Key Held"), TOGGLED("Toggled")
    }
}
