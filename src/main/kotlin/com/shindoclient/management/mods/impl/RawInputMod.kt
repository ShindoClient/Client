package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import net.java.games.input.ControllerEnvironment
import com.shindoclient.management.mods.Mod
import net.java.games.input.Mouse
import java.lang.Exception
import java.util.ArrayList
import kotlin.concurrent.Volatile

class RawInputMod : Mod(Icons.CONTROL_BUTTON_24, TranslateText.RAW_INPUT, TranslateText.RAW_INPUT_DESCRIPTION, ModCategory.OTHER, "", false) {
    private val mouseList = ArrayList<Mouse>()
    private var thread: MouseThread? = null

    private var initialised = false
    var isAvailable: Boolean = false
        private set
    @Volatile var dx: Float = 0f
        private set
    @Volatile var dy: Float = 0f
        private set

    @Volatile
    private var running = false

    init {
        instance = this
    }

    override fun onEnable() {
        super.onEnable()

        if (!initialised) {
            initialised = true
            this.isAvailable = true

            try {
                val env = ControllerEnvironment.getDefaultEnvironment()

                if (env.isSupported()) {
                    for (controller in env.getControllers()) {
                        if (controller is Mouse) {
                            mouseList.add(controller)
                        }
                    }
                } else {
                    this.isAvailable = false
                }
            } catch (e: Exception) {
                this.isAvailable = false
            }
        }

        running = true
        thread = MouseThread()
        thread!!.setDaemon(true)
        thread!!.start()
    }

    override fun onDisable() {
        super.onDisable()
        running = false
    }

    fun getThread(): MouseThread {
        return thread!!
    }

    inner class MouseThread : Thread() {
        override fun run() {
            while (running) {
                this.isAvailable = !mouseList.isEmpty()

                for (mouse in mouseList) {
                    if (!mouse.poll()) {
                        continue
                    }

                    val dx = mouse.getX().getPollData()
                    val dy = mouse.getY().getPollData()

                    if (org.lwjgl.input.Mouse.isGrabbed()) {
                        this@RawInputMod.dx += dx
                        this@RawInputMod.dy += dy
                    }
                }
            }
        }

        fun reset() {
            this@RawInputMod.dx = 0f
            this@RawInputMod.dy = 0f
        }
    }

    companion object {
        @JvmField val instance: RawInputMod?
    }
}
