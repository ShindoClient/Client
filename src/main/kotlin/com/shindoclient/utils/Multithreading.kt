package com.shindoclient.utils

import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicInteger


object Multithreading {
    private val SCHEDULED_COUNTER = AtomicInteger(1)
    private val WORKER_COUNTER = AtomicInteger(1)

    private val RUNNABLE_POOL: ScheduledExecutorService = Executors.newScheduledThreadPool(8) { r ->
        val t = Thread(r, "Glide-Scheduler-" + SCHEDULED_COUNTER.getAndIncrement())
        t.setDaemon(true)
        t
    }

    @JvmStatic
    var POOL: ExecutorService = ThreadPoolExecutor(2, 16, 60L, TimeUnit.SECONDS, LinkedBlockingQueue()) { r ->
        val t = Thread(r, "Shindo-Worker-" + WORKER_COUNTER.getAndIncrement())
        t.setDaemon(true)
        t
    }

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