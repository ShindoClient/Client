package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.java.games.input.ControllerEnvironment
import net.java.games.input.Mouse
import kotlin.concurrent.Volatile


class RawInputMod: Mod(Lucide.MousePointerClick, TranslateText.RAW_INPUT, TranslateText.RAW_INPUT_DESCRIPTION, ModCategory.OTHER, "", false) {
	
	private val mouseList = ArrayList<Mouse>()
	private lateinit var thread: MouseThread

	private var initialised: Boolean = false
	private var available: Boolean = false

	@Volatile private var dx: Float = 0f
	@Volatile private var dy: Float = 0f

	@Volatile private var running: Boolean = false
	init {
		instance = this
	}

	override fun onEnable() {
		super.onEnable()

		if (!initialised) {
			initialised = true
			available = true

			try {
				val env = ControllerEnvironment.getDefaultEnvironment()

				if (env.isSupported) {
					for (controller in env.controllers) {
						if (controller is Mouse) {
							mouseList.add(controller)
						}
					}
				} else {
					available = false
				}
			} catch (e: Exception) {
				available = false
			}
		}

		running = true
		thread = MouseThread()
		thread.setDaemon(true)
		thread.start()
	}

	override fun onDisable() {
		super.onDisable()
		running = false
	}

	fun getThread(): MouseThread {
		return thread
	}

	fun getDx(): Float {
		return dx
	}

	fun getDy(): Float {
		return dy
	}

	fun isAvailable(): Boolean {
		return available
	}

	inner class MouseThread: Thread() {
		override fun run() {
			while (running) {
				available = mouseList.isNotEmpty()

				for (mouse in mouseList) {
					if (!mouse.poll()) {
						continue
					}

					val dx = mouse.x.pollData
					val dy = mouse.y.pollData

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
		private lateinit var instance: RawInputMod

		@JvmStatic
		fun getInstance(): RawInputMod {
			return instance
		}
	}
}
