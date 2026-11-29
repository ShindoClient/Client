package com.shindoclient.management.mods.impl.appleskin

class FoodValues(val hunger: Int, val saturationModifier: Float) {
    val saturationIncrement: Float
        get() = hunger * saturationModifier * 2f

    override fun equals(o: Any?): Boolean {
        if (this === o) {
            return true
        }

        if (o !is FoodValues) {
            return false
        }

        val that = o
        return hunger == that.hunger && java.lang.Float.compare(that.saturationModifier, saturationModifier) == 0
    }

    override fun hashCode(): Int {
        var result = hunger
        result = 31 * result + (if (saturationModifier != +0.0f) java.lang.Float.floatToIntBits(saturationModifier) else 0)
        return result
    }
}
