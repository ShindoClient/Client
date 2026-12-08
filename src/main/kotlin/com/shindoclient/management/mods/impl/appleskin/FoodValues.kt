package com.shindoclient.management.mods.impl.appleskin


import kotlin.Any
import kotlin.Boolean
import kotlin.Int

import java.lang.Float.floatToIntBits

class FoodValues {

	@JvmField val hunger: Int
	@JvmField val saturationModifier: Float

	constructor(hunger: Int, saturationModifier: Float) {
		this.hunger = hunger
		this.saturationModifier = saturationModifier
	}

	fun getSaturationIncrement(): Float {
		return hunger * saturationModifier * 2f
	}

	override fun equals(o: Any?): Boolean {
		if (this === o) {
			return true
		}

		if (o !is FoodValues) {
			return false
		}

		return hunger == o.hunger && o.saturationModifier.compareTo(saturationModifier) == 0
	}

	override fun hashCode(): Int {
		var result = hunger
		result = 31 * result + (if (saturationModifier != 0.0f) floatToIntBits(saturationModifier) else 0)
		return result
	}
}
