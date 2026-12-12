package com.shindoclient.management.mods.impl

import com.shindoclient.events.EventTarget
import com.shindoclient.events.impl.EventPreRenderTick
import com.shindoclient.events.impl.EventToggleFullscreen
import com.shindoclient.injection.interfaces.IMixinMinecraft
import com.shindoclient.logger.ShindoLogger
import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import org.lwjgl.LWJGLException
import org.lwjgl.opengl.Display
import org.lwjgl.opengl.DisplayMode

class BorderlessFullscreenMod: Mod(Lucide.AppWindow, TranslateText.BORDERLESS_FULSCREEN, TranslateText.BORDERLESS_FULLSCREEN_DESCRIPTION, ModCategory.OTHER, "decorate", false) {
	private var prevX = 0
	private var prevY = 0
	private var prevWidth = 0
	private var prevHeight = 0

	private var fullscreenTime: Long = -1

	@EventTarget
	fun EventPreRenderTick.onRenderTick() {
		if (fullscreenTime != -1L && System.currentTimeMillis() - fullscreenTime >= 100) {
			fullscreenTime = -1

			if (mc.inGameHasFocus) {
				mc.mouseHelper.grabMouseCursor()
			}
		}
	}

	@EventTarget
	fun EventToggleFullscreen.onFullscreenToggle() {
		this.isApplyState = false
		setBorderlessFullscreen(this.state)
	}

	override fun onEnable() {
		super.onEnable()

		if (mc.isFullScreen) {
			setBorderlessFullscreen(true)
		}
	}

	override fun onDisable() {
		super.onDisable()

		if (mc.isFullScreen) {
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
				Display.setDisplayMode(DisplayMode(Display.getDesktopDisplayMode().width, Display.getDesktopDisplayMode().height))
				Display.setLocation(0, 0)
				(mc as IMixinMinecraft).`client$resizeWindow`(Display.getDesktopDisplayMode().width, Display.getDesktopDisplayMode().height)
			} else {
				Display.setDisplayMode(DisplayMode(prevWidth, prevHeight))
				Display.setLocation(prevX, prevY)
				(mc as IMixinMinecraft).`client$resizeWindow`(prevWidth, prevHeight)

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
