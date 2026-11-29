package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.nanovg.font.Icons
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.injection.interfaces.IMixinMinecraft
import com.shindoclient.events.impl.EventPreRenderTick
import com.shindoclient.events.impl.EventToggleFullscreen
import org.lwjgl.LWJGLException
import com.shindoclient.events.EventTarget
import com.shindoclient.management.mods.Mod
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.DisplayMode

class BorderlessFullscreenMod : Mod(Icons.WINDOW_24, TranslateText.BORDERLESS_FULSCREEN, TranslateText.BORDERLESS_FULLSCREEN_DESCRIPTION, ModCategory.OTHER, "decorate", false) {
    private var prevX = 0
    private var prevY = 0
    private var prevWidth = 0
    private var prevHeight = 0

    private var fullscreenTime: Long = -1

    @EventTarget fun onRenderTick(event: EventPreRenderTick?) {
        if (fullscreenTime != -1L && System.currentTimeMillis() - fullscreenTime >= 100) {
            fullscreenTime = -1

            if (mc.inGameHasFocus) {
                mc.mouseHelper.grabMouseCursor()
            }
        }
    }

    @EventTarget fun onFullscreenToggle(event: EventToggleFullscreen) {
        event.setApplyState(false)
        setBorderlessFullscreen(event.getState())
    }

    override fun onEnable() {
        super.onEnable()

        if (mc.isFullScreen()) {
            setBorderlessFullscreen(true)
        }
    }

    override fun onDisable() {
        super.onDisable()

        if (mc.isFullScreen()) {
            setBorderlessFullscreen(false)
            mc.toggleFullscreen()
            mc.toggleFullscreen()
        }
    }

    private fun setBorderlessFullscreen(state: Boolean) {
        try {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", state.toString())
            Display.setFullscreen(false)
            Display.setResizable(!state)

            if (state) {
                prevX = Display.getX()
                prevY = Display.getY()
                prevWidth = mc.displayWidth
                prevHeight = mc.displayHeight
                Display.setDisplayMode(DisplayMode(Display.getDesktopDisplayMode().getWidth(), Display.getDesktopDisplayMode().getHeight()))
                Display.setLocation(0, 0)
                (mc as IMixinMinecraft).resizeWindow(Display.getDesktopDisplayMode().getWidth(), Display.getDesktopDisplayMode().getHeight())
            } else {
                Display.setDisplayMode(DisplayMode(prevWidth, prevHeight))
                Display.setLocation(prevX, prevY)
                (mc as IMixinMinecraft).resizeWindow(prevWidth, prevHeight)

                if (mc.inGameHasFocus) {
                    mc.mouseHelper.ungrabMouseCursor()
                    fullscreenTime = System.currentTimeMillis()
                }
            }
        } catch (error: LWJGLException) {
            ShindoLogger.error("Could not totggle borderless fullscreen", error)
        }
    }
}
