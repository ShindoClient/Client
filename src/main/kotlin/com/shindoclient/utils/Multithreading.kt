package com.shindoclient.utils

import java.util.concurrent.*

object Multithreading {
    private val RUNNABLE_POOL: ScheduledExecutorService = Executors.newScheduledThreadPool(8) { r -> Thread(r) }

    @JvmStatic
    var POOL: ExecutorService = Executors.newCachedThreadPool { r -> Thread(r) }

    @JvmStatic
    fun schedule(r: Runnable, initialDelay: Long, delay: Long, unit: TimeUnit) {
        RUNNABLE_POOL.scheduleAtFixedRate(r, initialDelay, delay, unit)
    }

    @JvmStatic
    fun schedule(r: Runnable, delay: Long, unit: TimeUnit): ScheduledFuture<*> {
        return RUNNABLE_POOL.schedule(r, delay, unit)
    }

    @JvmStatic
    fun getTotal(): Int {
        return (POOL as ThreadPoolExecutor).getActiveCount()
    }
    @JvmStatic
    fun runAsync(runnable: Runnable) {
        POOL.execute(runnable)
    }
}