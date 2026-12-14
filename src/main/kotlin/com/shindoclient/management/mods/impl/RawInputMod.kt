package com.shindoclient.management.mods.impl

import com.shindoclient.management.language.TranslateText
import com.shindoclient.management.mods.Mod
import com.shindoclient.management.mods.ModCategory
import com.shindoclient.management.nanovg.font.lucide.Lucide
import net.java.games.input.ControllerEnvironment
import net.java.games.input.Mouse
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.Volatile


class RawInputMod: Mod(Lucide.MousePointerClick, TranslateText.RAW_INPUT, TranslateText.RAW_INPUT_DESCRIPTION, ModCategory.OTHER, "", false) {

	private val mouseList = ArrayList<Mouse>()
	private var thread: MouseThread? = null

	private var initialised = false

	@Volatile private var available = false
	private val dx = AtomicInteger()
	private val dy = AtomicInteger()

	@Volatile private var running = false

	init {
		instance = this
	}

	override fun onEnable() {
		super.onEnable()

		stopThread()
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

		available = mouseList.isNotEmpty()
		if (available) {
			running = true
			thread = MouseThread()
			thread!!.setName("Shindo-RawInput")
			thread!!.setDaemon(true)
			thread!!.start()
		}
	}

	override fun onDisable() {
		super.onDisable()
		stopThread()
	}

	private fun stopThread() {
		running = false
		if (thread != null) {
			thread!!.interrupt()
			try {
				thread!!.join(50)
			} catch (ignored: InterruptedException) {
			}
			thread = null
		}
		dx.set(0)
		dy.set(0)
	}


	fun getThread(): MouseThread? {
		return thread
	}

	fun getDx(): Float {
		return dx.get().toFloat()
	}

	fun getDy(): Float {
		return dy.get().toFloat()
	}

	fun consumeDx(): Int {
		return dx.getAndSet(0)
	}

	fun consumeDy(): Int {
		return dy.getAndSet(0)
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

					val pollDx = mouse.x.pollData.toInt()
					val pollDy = mouse.y.pollData.toInt()

					if (org.lwjgl.input.Mouse.isGrabbed()) {
						if (pollDx != 0) {
							dx.addAndGet(pollDx)
						}
						if (pollDy != 0) {
							dy.addAndGet(pollDy)
						}
					}
				}

				try {
					sleep(1)
				} catch (e: InterruptedException) {
					break
				}
			}
		}

		fun reset() {
			dx.set(0)
			dy.set(0)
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
