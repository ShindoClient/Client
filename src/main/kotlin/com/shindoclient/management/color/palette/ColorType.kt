package com.shindoclient.management.color.palette

enum class ColorType {
	DARKEST(0f), DARK(1f), NORMAL(2f), LIGHT(3f), LIGHTEST(4f);

	private val level: Float

	constructor(level: Float) {
		this.level = level
	}

	fun getLevel() = level

	fun getIndex() = level.toInt()
}
