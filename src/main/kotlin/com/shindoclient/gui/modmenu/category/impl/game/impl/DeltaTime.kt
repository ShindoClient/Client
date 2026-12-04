package com.shindoclient.gui.modmenu.category.impl.game.impl

class DeltaTime {
	private var lastTime: Long
	private var deltaTime: Float

	init {
		lastTime = System.nanoTime()
		deltaTime = 0f
	}

	fun update() {
		val currentTime = System.nanoTime()
		deltaTime = (currentTime - lastTime) / 1000000000.0f
		lastTime = currentTime
	}

	fun getDeltaTime(): Float {
		return deltaTime
	}

	companion object {
		private val dt: DeltaTime = DeltaTime()

		@JvmStatic
		fun getInstance(): DeltaTime {
			return dt
		}
	}

}