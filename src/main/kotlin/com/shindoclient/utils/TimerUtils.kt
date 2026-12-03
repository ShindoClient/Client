package com.shindoclient.utils

class TimerUtils {
    private var lastMs: Long = 0

    init {
        this.lastMs = 0L
    }

    fun reset() {
        this.lastMs = System.currentTimeMillis()
    }

    fun delay(nextDelay: Long): Boolean {
        return System.currentTimeMillis() - lastMs >= nextDelay
    }

    fun delay(nextDelay: Float, reset: Boolean): Boolean {
        if (System.currentTimeMillis() - lastMs >= nextDelay) {
            if (reset) {
                this.reset()
            }
            return true
        }
        return false
    }

    fun isDelayComplete(valueState: Double): Boolean {
        return System.currentTimeMillis() - lastMs >= valueState
    }

    fun getElapsedTime(): Long {
        return System.currentTimeMillis() - this.lastMs
    }

    fun getLastMs(): Long {
        return lastMs
    }

    fun setLastMs(lastMs: Long) {
        this.lastMs = lastMs
    }
}